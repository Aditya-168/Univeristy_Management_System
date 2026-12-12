package university;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Properties;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Local desktop client. Authentication uses a provisioned MySQL account. */
public final class UniversityApp {
    private record Field(String name, String type) {}
    private record Module(String title, String table, int keys, Field[] fields) {}
    private static Module module(String title, String table, int keys, String fields) {
        return new Module(title, table, keys, Arrays.stream(fields.split(" "))
            .map(s -> s.split(":")).map(a -> new Field(a[0], a[1])).toArray(Field[]::new));
    }
    private static final Module[] MODULES = {
        module("Departments", "departments", 1, "department_id:i name:s"),
        module("Students", "students", 1, "student_id:i full_name:s email:s department_id:i admission_year:i"),
        module("Faculty", "faculty", 1, "faculty_id:i full_name:s department_id:i"),
        module("Courses", "courses", 1, "course_id:i code:s title:s credits:i department_id:i"),
        module("Offerings", "offerings", 1, "offering_id:i course_id:i faculty_id:i academic_year:i semester:i"),
        module("Enrollments", "enrollments", 2, "student_id:i offering_id:i enrolled_on:d"),
        module("Results", "results", 2, "student_id:i offering_id:i mark:n"),
        module("Invoices", "invoices", 1, "invoice_id:i student_id:i academic_year:i semester:i amount:n"),
        module("Leave", "leave_requests", 1, "leave_id:i student_id:i start_date:d end_date:d status:s")
    };
    private static final String URL = System.getenv().getOrDefault("UMS_DB_URL",
        "jdbc:mysql://localhost:3306/university_management");
    private final String user;
    private final char[] password;
    private final JFrame frame = new JFrame("University Management System");
    private final JTabbedPane tabs = new JTabbedPane();

    private UniversityApp(String user, char[] password) {
        this.user = user; this.password = password.clone();
    }
    private static Connection open(String user, char[] password) throws SQLException {
        Properties props = new Properties();
        props.setProperty("user", user);
        props.setProperty("password", new String(password));
        props.setProperty("connectTimeout", "5000");
        props.setProperty("socketTimeout", "10000");
        return DriverManager.getConnection(URL, props);
    }
    private Connection connect() throws SQLException { return open(user, password); }

    public static void main(String[] args) throws Exception {
        if (args.length == 1 && args[0].equals("--verify")) {
            String u = System.getenv("UMS_DB_USER"), p = System.getenv("UMS_DB_PASSWORD");
            if (u == null || p == null) throw new IllegalStateException("Set UMS_DB_USER and UMS_DB_PASSWORD");
            char[] chars = p.toCharArray();
            try (Connection c = open(u, chars)) { DatabaseCheck.run(c); }
            finally { Arrays.fill(chars, '\0'); }
            return;
        }
        SwingUtilities.invokeLater(UniversityApp::login);
    }
    private static void login() {
        JTextField u = new JTextField(System.getenv().getOrDefault("UMS_DB_USER", ""), 20);
        JPasswordField p = new JPasswordField(20);
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Database user")); panel.add(u);
        panel.add(new JLabel("Database password")); panel.add(p);
        while (JOptionPane.showConfirmDialog(null, panel, "University database login",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            char[] secret = p.getPassword();
            try (Connection c = open(u.getText().trim(), secret);
                 PreparedStatement q = c.prepareStatement("SELECT COUNT(*) FROM departments");
                 ResultSet rs = q.executeQuery()) {
                rs.next();
                new UniversityApp(u.getText().trim(), secret).show();
                return;
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Login or database setup failed. Check the account and setup instructions.", "Connection failed", JOptionPane.ERROR_MESSAGE);
            } finally {
                Arrays.fill(secret, '\0'); p.setText("");
            }
        }
    }
    private void show() {
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(1120, 680); frame.setLocationRelativeTo(null);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) { Arrays.fill(password, '\0'); }
        });
        JPanel home = new JPanel(new BorderLayout(8,8));
        JLabel overview = new JLabel("<html><h1>University Management System</h1>"
            + "<p>Manage departments, students, teaching, enrollments, results, fees and leave.</p>"
            + "<p>Use the tabs to edit records or view reports. Refresh to load the latest database values.</p></html>");
        home.add(overview, BorderLayout.NORTH);
        tabs.addTab("Dashboard", home);
        for (Module m : MODULES) tabs.addTab(m.title(), new Editor(m));
        tabs.addTab("Payments", report("SELECT payment_id,invoice_id,amount,paid_on FROM payments ORDER BY payment_id", true));
        tabs.addTab("Exam report", report("SELECT * FROM v_student_results ORDER BY student_id,academic_year,semester,code", false));
        tabs.addTab("Fee balances", report("SELECT * FROM v_fee_balance ORDER BY student_id,academic_year,semester", false));
        frame.add(tabs); frame.setVisible(true);
    }
    private static DefaultTableModel model() {
        return new DefaultTableModel() {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
    }
    private void load(DefaultTableModel model, String sql, Object... args) {
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, args);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int count = md.getColumnCount();
                Object[] headers = new Object[count];
                for (int i=0;i<count;i++) headers[i]=md.getColumnLabel(i+1);
                DefaultTableModel temp = model(); temp.setColumnIdentifiers(headers);
                while (rs.next()) {
                    Object[] row = new Object[count];
                    for (int i=0;i<count;i++) row[i]=rs.getObject(i+1);
                    temp.addRow(row);
                }
                model.setDataVector(temp.getDataVector(), new java.util.Vector<>(Arrays.asList(headers)));
            }
        } catch (SQLException ex) { error(ex); }
    }
    private static void bind(PreparedStatement ps, Object[] args) throws SQLException {
        for (int i=0;i<args.length;i++) ps.setObject(i+1,args[i]);
    }
    private int execute(String sql, Object... args) throws SQLException {
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps,args); return ps.executeUpdate();
        }
    }
    private void error(Exception e) {
        String message = e instanceof SQLException ? ((SQLException)e).getSQLState()+": "+e.getMessage() : e.getMessage();
        JOptionPane.showMessageDialog(frame,message,"Operation failed",JOptionPane.ERROR_MESSAGE);
    }
    private static JButton button(String title, Runnable action) {
        JButton b = new JButton(title); b.addActionListener(e -> action.run()); return b;
    }
    private JPanel report(String sql, boolean payment) {
        JPanel panel = new JPanel(new BorderLayout(6,6));
        DefaultTableModel m = model();
        JTable table = new JTable(m); table.setAutoCreateRowSorter(true);
        JPanel actions = new JPanel(); actions.add(button("Refresh", () -> load(m,sql)));
        if (payment) actions.add(button("Record payment", () -> {
            Object[] values = form("Record payment", new Field[]{
                new Field("invoice_id","i"), new Field("amount","n"), new Field("paid_on","d")}, null,0);
            if (values == null) return;
            try (Connection c=connect(); CallableStatement ps=c.prepareCall("{call record_payment(?,?,?)}")) {
                bind(ps,values); ps.execute(); load(m,sql);
                JOptionPane.showMessageDialog(frame,"Payment recorded. Refresh Fee balances to see the update.");
            } catch (SQLException ex) { error(ex); }
        }));
        panel.add(actions,BorderLayout.NORTH); panel.add(new JScrollPane(table),BorderLayout.CENTER);
        return panel;
    }
    private Object[] form(String title, Field[] fields, Object[] defaults, int locked) {
        JPanel panel = new JPanel(new GridLayout(0,2,8,8));
        JTextField[] input = new JTextField[fields.length];
        for (int i=0;i<fields.length;i++) {
            panel.add(new JLabel(fields[i].name() + (fields[i].type().equals("d") ? " (YYYY-MM-DD)" : "")));
            input[i]=new JTextField(defaults==null?"":String.valueOf(defaults[i]),20);
            input[i].setEditable(i>=locked); panel.add(input[i]);
        }
        while (JOptionPane.showConfirmDialog(frame,panel,title,JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION) {
            try {
                Object[] values=new Object[fields.length];
                for (int i=0;i<fields.length;i++) {
                    String v=input[i].getText().trim();
                    if (v.isEmpty()) throw new IllegalArgumentException(fields[i].name()+" is required");
                    values[i]=switch(fields[i].type()) {
                        case "i" -> Integer.valueOf(v);
                        case "n" -> new BigDecimal(v);
                        case "d" -> java.sql.Date.valueOf(LocalDate.parse(v));
                        default -> v;
                    };
                }
                return values;
            } catch (RuntimeException ex) { error(ex); }
        }
        return null;
    }
    private final class Editor extends JPanel {
        private final Module m;
        private final DefaultTableModel data = model();
        private final JTable table = new JTable(data);
        private final String columns, where;
        Editor(Module m) {
            super(new BorderLayout(6,6)); this.m=m;
            columns=String.join(",",Arrays.stream(m.fields()).map(Field::name).toList());
            where=String.join(" AND ",Arrays.stream(m.fields()).limit(m.keys()).map(f -> f.name()+"=?").toList());
            table.setAutoCreateRowSorter(true); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            JPanel actions=new JPanel();
            actions.add(button("Refresh",this::refresh));
            actions.add(button("Search by first ID",() -> {
                String id=JOptionPane.showInputDialog(frame,"Enter "+m.fields()[0].name());
                if(id!=null) try { load(data,"SELECT "+columns+" FROM "+m.table()+" WHERE "+m.fields()[0].name()+"=?",Integer.valueOf(id.trim())); }
                catch(NumberFormatException ex){error(ex);}
            }));
            actions.add(button("Add",() -> edit(false)));
            actions.add(button("Update selected",() -> edit(true)));
            actions.add(button("Delete selected",this::delete));
            add(actions,BorderLayout.NORTH); add(new JScrollPane(table),BorderLayout.CENTER);
        }
        private void refresh(){load(data,"SELECT "+columns+" FROM "+m.table()+" ORDER BY "+m.fields()[0].name());}
        private Object[] selected(){
            int i=table.getSelectedRow();
            if(i<0){JOptionPane.showMessageDialog(frame,"Refresh and select a row first.");return null;}
            int row=table.convertRowIndexToModel(i);Object[] values=new Object[m.fields().length];
            for(int j=0;j<values.length;j++)values[j]=data.getValueAt(row,j);
            return values;
        }
        private void edit(boolean update){
            Object[] old=update?selected():null;if(update&&old==null)return;
            Object[] values=form(update?"Update "+m.title():"Add "+m.title(),m.fields(),old,update?m.keys():0);
            if(values==null)return;
            try {
                int changed;
                if(update){
                    String set=String.join(",",Arrays.stream(m.fields()).skip(m.keys()).map(f->f.name()+"=?").toList());
                    Object[] args=new Object[values.length];
                    System.arraycopy(values,m.keys(),args,0,values.length-m.keys());
                    System.arraycopy(old,0,args,values.length-m.keys(),m.keys());
                    changed=execute("UPDATE "+m.table()+" SET "+set+" WHERE "+where,args);
                }else{
                    String placeholders=String.join(",",Collections.nCopies(values.length,"?"));
                    changed=execute("INSERT INTO "+m.table()+" ("+columns+") VALUES ("+placeholders+")",values);
                }
                refresh();JOptionPane.showMessageDialog(frame,changed+" row(s) affected.");
            }catch(SQLException ex){error(ex);}
        }
        private void delete(){
            Object[] old=selected();if(old==null)return;
            if(JOptionPane.showConfirmDialog(frame,"Delete the selected record? Related records may prevent deletion.","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
            try{execute("DELETE FROM "+m.table()+" WHERE "+where,Arrays.copyOf(old,m.keys()));refresh();}
            catch(SQLException ex){error(ex);}
        }
    }
}
