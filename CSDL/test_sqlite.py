"""Run with Python 3. Uses in-memory databases only."""
import sqlite3, pathlib, re
main=pathlib.Path(__file__).resolve().parents[1]/'app/src/main'
schema=(main/'assets/ecogreen.sql').read_text(encoding='utf8')
source=(main/'java/com/example/ecogreen/data/EcoDatabase.kt').read_text(encoding='utf8')
sql=re.findall(r'"((?:INSERT|UPDATE|SELECT)[^"]+)"',source)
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
