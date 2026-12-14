-- Minimal synthetic schema for the modern portal, not a production migration.
CREATE TABLE IF NOT EXISTS myuser (
 uid INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100), sex VARCHAR(10), tel VARCHAR(30),
 pic VARCHAR(255), login VARCHAR(100) NOT NULL, pwd VARCHAR(255) NOT NULL, role VARCHAR(30) NOT NULL,
 UNIQUE(login, role)
);
CREATE TABLE IF NOT EXISTS fangyuan (
 fid INT AUTO_INCREMENT PRIMARY KEY, title VARCHAR(200), saleprice DECIMAL(18,2), rentprice DECIMAL(18,2),
 huxing VARCHAR(50), mianji DOUBLE, chaoxiang VARCHAR(50), louceng VARCHAR(50), zhuangxiu VARCHAR(50),
 type VARCHAR(30), status VARCHAR(30), faburenid INT, weituorenid INT, createtime TIMESTAMP,
 description VARCHAR(2000), xujiacount INT DEFAULT 0, pics VARCHAR(1000), area VARCHAR(100)
);
CREATE TABLE IF NOT EXISTS yuyue (
 yid INT AUTO_INCREMENT PRIMARY KEY, uid INT, tel VARCHAR(30), fid INT,
 ymessage VARCHAR(1000), createtime TIMESTAMP, receive VARCHAR(1000), receivetime TIMESTAMP, status VARCHAR(30)
);
CREATE INDEX IF NOT EXISTS idx_listing_status ON fangyuan(status);
CREATE INDEX IF NOT EXISTS idx_appointment_listing ON yuyue(fid, uid, status);

CREATE TABLE IF NOT EXISTS guanzhu (
 gid INT AUTO_INCREMENT PRIMARY KEY, uid INT NOT NULL, fid INT NOT NULL, UNIQUE(uid,fid)
);
CREATE TABLE IF NOT EXISTS pinglun (
 pid INT AUTO_INCREMENT PRIMARY KEY, fid INT NOT NULL, uid INT NOT NULL, content VARCHAR(1000), createtime TIMESTAMP
);
CREATE TABLE IF NOT EXISTS baike (
 bid INT AUTO_INCREMENT PRIMARY KEY, title VARCHAR(200), daan VARCHAR(4000), createtime TIMESTAMP
);
CREATE TABLE IF NOT EXISTS hetong (
 hid INT AUTO_INCREMENT PRIMARY KEY, title VARCHAR(200), path VARCHAR(255)
);
CREATE INDEX IF NOT EXISTS idx_comment_listing ON pinglun(fid,pid);
