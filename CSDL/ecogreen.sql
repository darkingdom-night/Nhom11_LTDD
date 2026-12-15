PRAGMA foreign_keys = ON;
-- statement
CREATE TABLE products (
 id TEXT PRIMARY KEY NOT NULL, emoji TEXT NOT NULL, name TEXT NOT NULL,
 price INTEGER NOT NULL CHECK(price>=0), category TEXT NOT NULL,
 origin TEXT NOT NULL, description TEXT NOT NULL,
 stock INTEGER NOT NULL DEFAULT 30 CHECK(stock BETWEEN 0 AND 1000000)
);
-- statement
CREATE TABLE receiver (
 id INTEGER PRIMARY KEY CHECK(id=1), name TEXT NOT NULL, phone TEXT NOT NULL, address TEXT NOT NULL
);
-- statement
CREATE TABLE cart (
 product_id TEXT PRIMARY KEY NOT NULL REFERENCES products(id),
 quantity INTEGER NOT NULL CHECK(quantity BETWEEN 1 AND 100)
);
-- statement
CREATE TABLE favorites (
 product_id TEXT PRIMARY KEY NOT NULL REFERENCES products(id)
);
-- statement
CREATE TABLE reviews (
 id INTEGER PRIMARY KEY, product_id TEXT NOT NULL REFERENCES products(id),
 name TEXT NOT NULL, comment TEXT NOT NULL, stars INTEGER NOT NULL CHECK(stars BETWEEN 1 AND 5)
);
-- statement
CREATE INDEX reviews_by_product ON reviews(product_id,id);
-- statement
CREATE TABLE orders (
 id INTEGER PRIMARY KEY AUTOINCREMENT, created_at TEXT NOT NULL, status TEXT NOT NULL,
 total INTEGER NOT NULL CHECK(total>=0), name TEXT NOT NULL, phone TEXT NOT NULL,
 address TEXT NOT NULL, note TEXT NOT NULL, stock_reserved INTEGER NOT NULL CHECK(stock_reserved IN (0,1))
);
-- statement
CREATE TABLE order_items (
 order_id INTEGER NOT NULL REFERENCES orders(id),
 product_id TEXT NOT NULL REFERENCES products(id), product_name TEXT NOT NULL,
 quantity INTEGER NOT NULL CHECK(quantity>0), unit_price INTEGER NOT NULL CHECK(unit_price>=0),
 PRIMARY KEY(order_id,product_id)
);
-- statement
CREATE INDEX items_by_product ON order_items(product_id);
-- statement
CREATE TRIGGER reserve_stock AFTER INSERT ON order_items
WHEN (SELECT stock_reserved FROM orders WHERE id=NEW.order_id)=1
BEGIN
 UPDATE products SET stock=stock-NEW.quantity WHERE id=NEW.product_id;
END;
-- statement
CREATE TRIGGER return_stock AFTER UPDATE OF stock_reserved ON orders
WHEN OLD.stock_reserved=1 AND NEW.stock_reserved=0 AND NEW.status='Đã hủy (mô phỏng)'
BEGIN
 UPDATE products SET stock=stock+(SELECT quantity FROM order_items WHERE order_id=NEW.id AND product_id=products.id)
 WHERE id IN (SELECT product_id FROM order_items WHERE order_id=NEW.id);
END;
-- statement
INSERT INTO products(id,emoji,name,price,category,origin,description) VALUES('CT01','🍅','Cà chua Đà Lạt',35000,'Rau củ','Đà Lạt, Lâm Đồng','Cà chua tươi, canh tác theo quy trình an toàn.');
-- statement
INSERT INTO products(id,emoji,name,price,category,origin,description) VALUES('XL02','🥬','Xà lách búp',25000,'Rau lá','Đà Lạt, Lâm Đồng','Xà lách xanh, thu hoạch trong ngày.');
-- statement
INSERT INTO products(id,emoji,name,price,category,origin,description) VALUES('CR03','🥕','Cà rốt hữu cơ',29000,'Rau củ','Đơn Dương, Lâm Đồng','Cà rốt giòn ngọt, có thông tin vùng trồng.');
-- statement
INSERT INTO products(id,emoji,name,price,category,origin,description) VALUES('BR04','🎃','Bí đỏ',32000,'Rau củ','Gia Lai','Bí đỏ tuyển chọn từ nông hộ địa phương.');
-- statement
INSERT INTO products(id,emoji,name,price,category,origin,description) VALUES('DL05','🍓','Dâu tây',89000,'Trái cây','Đà Lạt, Lâm Đồng','Dâu tây tươi, đóng hộp theo lô.');
-- statement
INSERT INTO products(id,emoji,name,price,category,origin,description) VALUES('BC06','🥦','Bông cải xanh',42000,'Rau lá','Đơn Dương, Lâm Đồng','Bông cải xanh chọn lọc.');
-- statement
INSERT INTO products(id,emoji,name,price,category,origin,description) VALUES('CH07','🍊','Cam sành',39000,'Trái cây','Vĩnh Long','Cam sành theo mùa, vị chua ngọt.');
-- statement
INSERT INTO products(id,emoji,name,price,category,origin,description) VALUES('KT08','🥔','Khoai tây',31000,'Rau củ','Đà Lạt, Lâm Đồng','Khoai tây tươi, phù hợp nhiều món ăn.');
-- statement
CREATE TABLE users (
 username TEXT PRIMARY KEY NOT NULL COLLATE NOCASE,
 role TEXT NOT NULL CHECK(role IN ('customer','supplier','admin','warehouse','delivery')),
 salt TEXT NOT NULL UNIQUE, password_hash TEXT NOT NULL
);
-- statement
INSERT INTO users VALUES('customer','customer','Pm0O+EuCjJgVT6jyyZez+w==','7Llkj2+2zq8BVFYK789wekcR6fc=');
-- statement
INSERT INTO users VALUES('supplier','supplier','TiQB2A50N+TpvPce8QaYNQ==','JdU9ksI/B+38IDdJumfcmR8rj78=');
-- statement
INSERT INTO users VALUES('admin','admin','mrCA97NJp9pAE5fe1I0fzw==','z53Xfm7ZpNTJhx/nTBVbmy8+ZLA=');
-- statement
INSERT INTO users VALUES('warehouse','warehouse','y8UluEcL+4lfer+DN3mGXw==','PLnVxqCHt2b57EgQqAUV+DmaTBs=');
-- statement
INSERT INTO users VALUES('shipper','delivery','V3RcqVGbnywhJJW2Xa68kw==','Ca34S1q/gUJkk8Q7SBF4V97FRpM=');
-- statement
PRAGMA user_version=2;
