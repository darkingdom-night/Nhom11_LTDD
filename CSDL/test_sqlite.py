"""Run with Python 3. Uses in-memory databases only."""
import sqlite3, pathlib, re
main=pathlib.Path(__file__).resolve().parents[1]/'app/src/main'
schema=(main/'assets/ecogreen.sql').read_text(encoding='utf8')
source=(main/'java/com/example/ecogreen/data/EcoDatabase.kt').read_text(encoding='utf8')
sql=re.findall(r'"((?:INSERT|UPDATE|SELECT)[^"]+)"',source)
sql=[s for s in sql if s != "INSERT INTO users"]  # startsWith filter in onUpgrade
def stmt(prefix):
    return next(s for s in sql if s.startswith(prefix))
db=sqlite3.connect(':memory:')
q=db.execute
q('PRAGMA foreign_keys=ON')
for s in schema.split('-- statement'):
    if not s.strip().startswith('PRAGMA'): q(s)
assert q('select count(*),sum(stock) from products').fetchone()==(8,240)
for s in sql: q('EXPLAIN '+s,[None]*s.count('?'))
def stock():
    return q(stmt('SELECT stock'),('CT01',)).fetchone()[0]
def order():
    with db:
        price=q(stmt('SELECT sum')).fetchone()[0]
        key=q(stmt('INSERT INTO orders(created'),('15/12/2026 09:30',price,'An','0000000000','A','')).lastrowid
        q(stmt('INSERT INTO order_items('),(key,))
        q('DELETE FROM cart')
        return key
def reject(fn):
    try:
        with db: fn()
    except sqlite3.IntegrityError: return
    raise AssertionError('Unexpected success')
db.commit()
reject(lambda:q('INSERT INTO cart VALUES("bad",1)'))
reject(lambda:q('INSERT INTO cart VALUES("CT01",101)'))
reject(lambda:q(stmt('INSERT INTO reviews'),('CT01','An','OK',6)))
q("insert into cart values('CT01',2),('XL02',3)")
db.commit()
key=order()
assert stock()==28 and q('SELECT total FROM orders').fetchone()==(145000,)
assert not q('SELECT * FROM cart').fetchall()
q("update products set price=36000 where id='CT01'")
assert q("select unit_price from order_items where product_id='CT01'").fetchone()==(35000,)
cancel=stmt('UPDATE orders SET status='+"'")
assert q(cancel,(key,)).rowcount==1 and stock()==30
assert q(cancel,(key,)).rowcount==0 and stock()==30
assert q('select sum(stock) from products').fetchone()==(240,)
q("insert into cart values('CT01',2),('XL02',31)")
db.commit()
reject(order)
assert stock()==30 and q('select count(*) from orders').fetchone()==(1,)
assert len(q('select * from cart').fetchall())==2
q(stmt('UPDATE products SET stock=?'),(28,'CT01'))
q(stmt('INSERT INTO orders(id'),(2,'T','Đã tiếp nhận (mô phỏng)',70000,'An','','',''))
q(stmt('INSERT OR IGNORE INTO order_items'),(2,2,'CT01'))
q(stmt('UPDATE orders SET stock_reserved'),(2,))
assert stock()==28
assert q(cancel,(2,)).rowcount==1 and stock()==30
assert not q('pragma foreign_key_check').fetchall() and q('pragma integrity_check').fetchone()==('ok',)
print('PASS: schema, SQL syntax, constraints, checkout, snapshot, cancellation, rollback, legacy stock, integrity')

import hashlib,base64,hmac
accounts=dict(customer='customer',supplier='supplier',admin='admin',warehouse='warehouse',shipper='delivery')
def login(conn,name,password):
    user=conn.execute('SELECT role,salt,password_hash FROM users WHERE username=?',(name,)).fetchone()
    if not user:return None
    role,salt,h=user
    actual=hashlib.pbkdf2_hmac('sha1',password.encode(),base64.b64decode(salt),240000,20)
    return role if hmac.compare_digest(actual,base64.b64decode(h)) else None
assert q('select count(*) from users').fetchone()==(5,)
for name,role in accounts.items():
    assert login(db,name,'Eco@123456')==role
    assert login(db,name,'wrong') is None
assert login(db,'unknown','Eco@123456') is None
before=q('select * from orders').fetchall()
q('DROP TABLE users')
q('PRAGMA user_version=1')
upgrade=[s.strip() for s in schema.split('-- statement') if s.strip().startswith(('CREATE TABLE users','INSERT INTO users'))]
assert len(upgrade)==6
with db:
    for s in upgrade:q(s)
    q('PRAGMA user_version=2')
assert before==q('select * from orders').fetchall()
sample=sqlite3.connect((main.parents[2]/'CSDL/ecogreen.db').resolve().as_uri()+'?mode=ro',uri=True)
assert sample.execute('PRAGMA user_version').fetchone()==(2,)
assert sample.execute('select * from users order by username').fetchall()==q('select * from users order by username').fetchall()
assert sample.execute('pragma integrity_check').fetchone()==('ok',)
print('PASS: five role mappings, passwords accepted/rejected, unknown user, v1 upgrade, sample database')
