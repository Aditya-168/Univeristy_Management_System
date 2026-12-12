USE university_management;
-- The procedure serializes payments on the invoice row. All application payments
-- should use this procedure; direct INSERT privileges must be restricted in deployment.
DELIMITER //
CREATE PROCEDURE record_payment(IN p_invoice INT, IN p_amount DECIMAL(10,2), IN p_date DATE)
BEGIN
 DECLARE v_bill DECIMAL(10,2) DEFAULT NULL;
 DECLARE v_paid DECIMAL(10,2);
 DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; RESIGNAL; END;
 START TRANSACTION;
 SELECT amount INTO v_bill FROM invoices WHERE invoice_id=p_invoice FOR UPDATE;
 IF v_bill IS NULL OR p_amount IS NULL OR p_amount<=0 OR p_date IS NULL THEN
  SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Invalid payment';
 END IF;
 SELECT COALESCE(SUM(amount),0) INTO v_paid FROM payments WHERE invoice_id=p_invoice;
 IF v_paid+p_amount>v_bill THEN
  SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Payment exceeds outstanding balance';
 END IF;
 INSERT INTO payments(invoice_id,amount,paid_on) VALUES (p_invoice,p_amount,p_date);
 COMMIT;
END//
DELIMITER ;
-- Optional demonstration (changes seed balances): CALL record_payment(42,5000,'2025-09-01');
