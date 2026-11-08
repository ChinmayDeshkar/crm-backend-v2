--Update
--Payment statuses
INSERT INTO tb_code (
    cde_code,
    num_codetype,
    txt_shortdesc,
    txt_desc,
    dte_created
) VALUES (
             'PENDING',
             (select num_codetype from tb_codetype where cde_codetype = 'PAYMENT_STATUS'),
             'Pending Payment status',
             'Payment is pending and awaiting confirmation.',
             CURRENT_TIMESTAMP
         );

INSERT INTO tb_code (
    cde_code,
    num_codetype,
    txt_shortdesc,
    txt_desc,
    dte_created
) VALUES (
             'PAID',
             (select num_codetype from tb_codetype where cde_codetype = 'PAYMENT_STATUS'),
             'Paid Payment status',
             'Payment has been received and processed.',
             CURRENT_TIMESTAMP
         );

--Order Statuses
INSERT INTO tb_code (
    cde_code,
    num_codetype,
    txt_shortdesc,
    txt_desc,
    dte_created
) VALUES (
             'CREATED',
             (select num_codetype from tb_codetype where cde_codetype = 'ORDER_STATUS'),
             'Created Order status',
             'Order has been created but not yet processed.',
             CURRENT_TIMESTAMP
         );

INSERT INTO tb_code (
    cde_code,
    num_codetype,
    txt_shortdesc,
    txt_desc,
    dte_created
) VALUES (
             'PROCESSING',
             (select num_codetype from tb_codetype where cde_codetype = 'ORDER_STATUS'),
             'Processing Order status',
             'Order is being processed.',
             CURRENT_TIMESTAMP
         );

INSERT INTO tb_code (
    cde_code,
    num_codetype,
    txt_shortdesc,
    txt_desc,
    dte_created
) VALUES (
             'HOLD',
             (select num_codetype from tb_codetype where cde_codetype = 'ORDER_STATUS'),
             'On Hold Order status',
             'Order is on hold and not currently being processed.',
             CURRENT_TIMESTAMP
         );

INSERT INTO tb_code (
    cde_code,
    num_codetype,
    txt_shortdesc,
    txt_desc,
    dte_created
) VALUES (
             'READY',
             (select num_codetype from tb_codetype where cde_codetype = 'ORDER_STATUS'),
             'Ready Order status',
             'Order is ready for pickup.',
             CURRENT_TIMESTAMP
         );

INSERT INTO tb_code (
    cde_code,
    num_codetype,
    txt_shortdesc,
    txt_desc,
    dte_created
) VALUES (
             'COMPLETED',
             (select num_codetype from tb_codetype where cde_codetype = 'ORDER_STATUS'),
             'Completed Order status',
             'Order has been completed.',
             CURRENT_TIMESTAMP
         );

INSERT INTO tb_code (
    cde_code,
    num_codetype,
    txt_shortdesc,
    txt_desc,
    dte_created
) VALUES (
             'DELIVERED',
             (select num_codetype from tb_codetype where cde_codetype = 'ORDER_STATUS'),
             'Delivered Order status',
             'Order has been delivered.',
             CURRENT_TIMESTAMP
         );

INSERT INTO tb_code (
    cde_code,
    num_codetype,
    txt_shortdesc,
    txt_desc,
    dte_created
) VALUES (
             'CANCELLED',
             (select num_codetype from tb_codetype where cde_codetype = 'ORDER_STATUS'),
             'Cancelled Order status',
             'Order has been cancelled.',
             CURRENT_TIMESTAMP
         );

--Payment Method codes
INSERT INTO tb_code (
    cde_code,
    num_codetype,
    txt_shortdesc,
    txt_desc,
    dte_created
) VALUES (
             'UPI',
             (select num_codetype from tb_codetype where cde_codetype = 'PAYMENT_METHOD'),
             'Payment Method - UPI',
             'Payment Method - UPI',
             CURRENT_TIMESTAMP
         );

INSERT INTO tb_code (
    cde_code,
    num_codetype,
    txt_shortdesc,
    txt_desc,
    dte_created
) VALUES (
             'CARD',
             (select num_codetype from tb_codetype where cde_codetype = 'PAYMENT_METHOD'),
             'Payment Method - Card',
             'Payment Method - Card',
             CURRENT_TIMESTAMP
         );

INSERT INTO tb_code (
    cde_code,
    num_codetype,
    txt_shortdesc,
    txt_desc,
    dte_created
) VALUES (
             'CASH',
             (select num_codetype from tb_codetype where cde_codetype = 'PAYMENT_METHOD'),
             'Payment Method - Cash',
             'Payment Method - Cash',
             CURRENT_TIMESTAMP
         );