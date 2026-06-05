-- Fix full-payment routine.
-- V5 defined the trigger on the bills table but the function referenced
-- NEW.bill_id (which only exists on payments), breaking every bills INSERT/UPDATE
-- on PostgreSQL. Recreate the routine on the payments table where NEW.bill_id is valid,
-- recompute the paid total from payments, and notify idempotently.

DROP TRIGGER IF EXISTS trg_full_payment ON bills;
DROP FUNCTION IF EXISTS process_full_payment();

CREATE OR REPLACE FUNCTION process_full_payment()
RETURNS TRIGGER AS $$
DECLARE
    v_bill bills%ROWTYPE;
    v_customer customers%ROWTYPE;
    v_total_paid DECIMAL(15, 2);
BEGIN
    SELECT * INTO v_bill FROM bills WHERE id = NEW.bill_id;
    SELECT COALESCE(SUM(amount_paid), 0) INTO v_total_paid FROM payments WHERE bill_id = NEW.bill_id;

    IF v_total_paid >= v_bill.total_amount THEN
        UPDATE bills
        SET status = 'PAID', amount_paid = v_total_paid, outstanding_balance = 0
        WHERE id = NEW.bill_id;

        IF NOT EXISTS (
            SELECT 1 FROM notifications
            WHERE bill_id = NEW.bill_id AND notification_type = 'PAYMENT_COMPLETE'
        ) THEN
            SELECT * INTO v_customer FROM customers WHERE id = v_bill.customer_id;
            INSERT INTO notifications (customer_id, bill_id, message, notification_type, created_at)
            VALUES (v_customer.id, v_bill.id,
                'Dear ' || v_customer.full_names || ', Your ' ||
                LPAD(v_bill.billing_month::TEXT, 2, '0') || '/' || v_bill.billing_year ||
                ' utility bill of ' || v_bill.total_amount || ' FRW has been successfully processed.',
                'PAYMENT_COMPLETE', NOW());
        END IF;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_full_payment
AFTER INSERT ON payments FOR EACH ROW
EXECUTE FUNCTION process_full_payment();
