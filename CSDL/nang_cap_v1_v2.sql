BEGIN;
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
COMMIT;
