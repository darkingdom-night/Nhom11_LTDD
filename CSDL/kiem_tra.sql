-- Chạy riêng từng câu lệnh trong Database Inspector.
SELECT id, name, price, stock FROM products ORDER BY id;
SELECT c.product_id,p.name,c.quantity,p.price*c.quantity AS subtotal
FROM cart c JOIN products p ON p.id=c.product_id;
SELECT o.id,o.status,o.stock_reserved,o.total,i.product_name,i.quantity,i.unit_price,
       i.quantity*i.unit_price AS subtotal
FROM orders o JOIN order_items i ON i.order_id=o.id ORDER BY o.id DESC;
SELECT product_id,COUNT(*) AS reviews_count,AVG(stars) AS avg_stars FROM reviews GROUP BY product_id;
SELECT p.name FROM favorites f JOIN products p ON f.product_id=p.id;
SELECT * FROM receiver;
PRAGMA foreign_key_check;
PRAGMA integrity_check;
SELECT username, role FROM users ORDER BY username;
