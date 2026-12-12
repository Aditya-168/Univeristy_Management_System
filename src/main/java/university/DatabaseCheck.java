package university;

import java.sql.*;

/** Integration verification for a disposable database loaded with the sample data. */
final class DatabaseCheck {
    static void run(Connection c) throws SQLException {
        check(c,"SELECT COUNT(*) FROM students",4);
        check(c,"SELECT COUNT(*) FROM departments",2);
        check(c,"SELECT COUNT(*) FROM faculty",2);
        check(c,"SELECT COUNT(*) FROM courses",3);
        check(c,"SELECT COUNT(*) FROM offerings",3);
        check(c,"SELECT COUNT(*) FROM enrollments",6);
        check(c,"SELECT COUNT(*) FROM results",5);
        check(c,"SELECT COUNT(*) FROM v_student_results",5);
        check(c,"SELECT COUNT(*) FROM invoices",4);
        check(c,"SELECT COUNT(*) FROM payments",4);
        check(c,"SELECT COUNT(*) FROM leave_requests",2);
        check(c,"SELECT SUM(balance) FROM v_fee_balance",85000);
        c.setAutoCommit(false);
        try {
            try(PreparedStatement ps=c.prepareStatement("INSERT INTO students VALUES (?,?,?,?,?)")){
                ps.setInt(1,999);ps.setString(2,"Test O'Neil");ps.setString(3,"test@example.invalid");
                ps.setInt(4,1);ps.setInt(5,2025);ps.executeUpdate();
            }
            check(c,"SELECT COUNT(*) FROM students WHERE student_id=999",1);
            try(PreparedStatement ps=c.prepareStatement("UPDATE students SET department_id=? WHERE student_id=?")){
                ps.setInt(1,2);ps.setInt(2,999);ps.executeUpdate();
            }
            check(c,"SELECT department_id FROM students WHERE student_id=999",2);
            try(PreparedStatement ps=c.prepareStatement("DELETE FROM students WHERE student_id=?")){
                ps.setInt(1,999);ps.executeUpdate();
            }
            check(c,"SELECT COUNT(*) FROM students WHERE student_id=999",0);
        }finally{c.rollback();c.setAutoCommit(true);}
        // Rejected overpayment must leave the balance unchanged.
        boolean rejected=false;
        try(CallableStatement call=c.prepareCall("{call record_payment(?,?,?)}")){
            call.setInt(1,42);call.setBigDecimal(2,new java.math.BigDecimal("40001"));
            call.setDate(3,Date.valueOf("2025-09-01"));call.execute();
        }catch(SQLException ex){if(!"45000".equals(ex.getSQLState()))throw ex;rejected=true;}
        if(!rejected)throw new SQLException("Overpayment was not rejected");
        check(c,"SELECT balance FROM v_fee_balance WHERE invoice_id=42",40000);
        // Accepted payment test: disposable database only. Restore sample data afterwards.
        try {
            try(CallableStatement call=c.prepareCall("{call record_payment(?,?,?)}")){
                call.setInt(1,42);call.setBigDecimal(2,new java.math.BigDecimal("123.45"));
                call.setDate(3,Date.valueOf("2099-01-01"));call.execute();
            }
            check(c,"SELECT COUNT(*) FROM payments WHERE invoice_id=42 AND amount=123.45 AND paid_on='2099-01-01'",1);
        } finally {
            try(PreparedStatement ps=c.prepareStatement("DELETE FROM payments WHERE invoice_id=42 AND amount=123.45 AND paid_on='2099-01-01'")){ps.executeUpdate();}
        }
        check(c,"SELECT SUM(balance) FROM v_fee_balance",85000);
        System.out.println("Database integration checks passed.");
    }
    private static void check(Connection c,String sql,long expected)throws SQLException{
        try(PreparedStatement ps=c.prepareStatement(sql);ResultSet rs=ps.executeQuery()){
            if(!rs.next()||rs.getBigDecimal(1).compareTo(java.math.BigDecimal.valueOf(expected))!=0)
                throw new SQLException("Check failed: "+sql+"; expected "+expected);
        }
        System.out.println("PASS: "+sql);
    }
}
