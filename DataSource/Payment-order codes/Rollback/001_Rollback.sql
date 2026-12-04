-- Rollback
--Payment Statuses
DELETE from tb_code where cde_code = 'PENDING';
DELETE from tb_code where cde_code = 'PAID';

--Order Statuses
DELETE from tb_code where cde_code = 'CREATED';
DELETE from tb_code where cde_code = 'PROCESSING';
DELETE from tb_code where cde_code = 'HOLD';
DELETE from tb_code where cde_code = 'READY';
DELETE from tb_code where cde_code = 'COMPLETED';
DELETE from tb_code where cde_code = 'DELIVERED';
DELETE from tb_code where cde_code = 'CANCELLED';
