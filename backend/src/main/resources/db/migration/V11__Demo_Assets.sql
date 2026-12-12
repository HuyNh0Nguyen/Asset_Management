-- =====================================================================
-- V11 — Dữ liệu demo: tài sản cá biệt, lô, dòng khai sinh T01, bộ đếm mã
-- Chỉ nạp khi app.seed-demo=true (DemoSeedFlywayCustomizer); chạy SAU V10 (định dạng mã mới)
-- UUID demo: 00000000-0000-7000-8000-00000d00GGNN
--   09 tài sản cá biệt · 10 lô · 11 T01 của tài sản · 12 T01 của lô · 13 bộ đếm mã
-- Mã và ngày đều tương đối theo năm / ngày hiện tại
-- Bất biến:
--   - Mỗi tài sản / lô có đúng một dòng T01 (NULL -> AVAILABLE, quantity = 1 / số lượng lô)
--   - Mọi tài sản AVAILABLE, mọi lô available_quantity = quantity; không DISPOSED, không cấp phát
--   - code_sequences.next_value = số lớn nhất đã dùng + 1 (thiếu thì lần nhập đầu va uk_assets_code)
--   - attributes_json hợp lệ theo định nghĩa của V9, trừ khóa screen (INACTIVE) có chủ đích
-- =====================================================================

SET @now = NOW(6);
SET @today = CURDATE();
SET @year = YEAR(@today);
SET @u_qlts_giang = '00000000-0000-7000-8000-00000d000407';

-- Mốc nhập theo đợt - kẹp trong năm hiện tại để năm trong mã khớp ngày tạo
SET @year_start = TIMESTAMP(MAKEDATE(@year, 1));
SET @t1 = GREATEST(@year_start, DATE_SUB(@now, INTERVAL 150 DAY));
SET @t2 = GREATEST(@year_start, DATE_SUB(@now, INTERVAL 90 DAY));
SET @t3 = GREATEST(@year_start, DATE_SUB(@now, INTERVAL 45 DAY));
SET @t4 = GREATEST(@year_start, DATE_SUB(@now, INTERVAL 10 DAY));

-- Tiền tố mã: <MÃ LOẠI>-<NĂM>-<5 SỐ> · <MÃ LOẠI>-L<NĂM>-<4 SỐ>
SET @lap   = CONCAT('LAP-', @year, '-');
SET @mon   = CONCAT('MON-', @year, '-');
SET @srv   = CONCAT('SRV-', @year, '-');
SET @prj   = CONCAT('PRJ-', @year, '-');
SET @car   = CONCAT('CAR-', @year, '-');
SET @chair = CONCAT('CHAIR-L', @year, '-');
SET @mouse = CONCAT('MOUSE-L', @year, '-');

-- Đơn vị (V7, V8) - chỉ BRANCH / DEPARTMENT đang ACTIVE
SET @org_hq_adm   = '00000000-0000-7000-8000-000000000103';
SET @org_hn_btgd  = '00000000-0000-7000-8000-00000d000101';
SET @org_hn_bgd   = '00000000-0000-7000-8000-00000d000102';
SET @org_hn_kt    = '00000000-0000-7000-8000-00000d000103';
SET @org_hn_kt_ht = '00000000-0000-7000-8000-00000d000104';
SET @org_hn_ktoan = '00000000-0000-7000-8000-00000d000105';
SET @org_hcm_bgd  = '00000000-0000-7000-8000-00000d000107';
SET @org_hcm_kd   = '00000000-0000-7000-8000-00000d000108';

-- Loại tài sản (V9)
SET @type_lap   = '00000000-0000-7000-8000-00000d000601';
SET @type_mon   = '00000000-0000-7000-8000-00000d000602';
SET @type_srv   = '00000000-0000-7000-8000-00000d000603';
SET @type_prj   = '00000000-0000-7000-8000-00000d000604';
SET @type_car   = '00000000-0000-7000-8000-00000d000605';
SET @type_chair = '00000000-0000-7000-8000-00000d000606';
SET @type_mouse = '00000000-0000-7000-8000-00000d000607';

-- Nhà cung cấp (V9) - An Khang đã INACTIVE
SET @sup_cntt     = '00000000-0000-7000-8000-00000d000801';
SET @sup_noi_that = '00000000-0000-7000-8000-00000d000802';
SET @sup_oto      = '00000000-0000-7000-8000-00000d000803';
SET @sup_an_khang = '00000000-0000-7000-8000-00000d000804';

-- ---------------------------------------------------------------------
-- 1. Tài sản cá biệt - [TC] để NULL (phần tài chính ghi sau)
-- ---------------------------------------------------------------------
INSERT INTO assets (id, code, asset_type_id, name, serial_number, manufacturer, supplier_id, warranty_expiry_date,
                    managing_unit_id, attributes_json, technical_note, status,
                    created_by, updated_by, created_at, updated_at)
VALUES
  -- Laptop: 25 chiếc - 20 WINDOWS, 5 MACOS (đều ở chi nhánh HN), 0 LINUX
  -- Đợt 1 - kho chung Phòng Hành chính HN
  ('00000000-0000-7000-8000-00000d000901', CONCAT(@lap, '00001'), @type_lap, 'Dell Latitude 5440', '8H2KQ73', 'Dell', @sup_cntt,
   DATE_ADD(@today, INTERVAL 18 MONTH), @org_hq_adm,
   '{"cpu": "Intel Core i5-1345U", "ram": 16, "storage": 512, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t1, @t1),
  ('00000000-0000-7000-8000-00000d000902', CONCAT(@lap, '00002'), @type_lap, 'Dell Latitude 5440', '9J4LR84', 'Dell', @sup_cntt,
   DATE_ADD(@today, INTERVAL 18 MONTH), @org_hq_adm,
   '{"cpu": "Intel Core i5-1345U", "ram": 16, "storage": 512, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t1, @t1),
  -- Hai laptop mang khóa screen (thuộc tính INACTIVE): dòng chỉ đọc "ngừng dùng", giá trị giữ nguyên khi sửa
  ('00000000-0000-7000-8000-00000d000903', CONCAT(@lap, '00003'), @type_lap, 'Dell Latitude 5420', '3F7MN21', 'Dell', @sup_cntt,
   DATE_SUB(@today, INTERVAL 2 MONTH), @org_hq_adm,
   '{"cpu": "Intel Core i5-1145G7", "ram": 8, "storage": 256, "os": "WINDOWS", "screen": 14}', 'Máy cũ chuyển về kho, pin chai nhẹ',
   'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t1, @t1),
  ('00000000-0000-7000-8000-00000d000904', CONCAT(@lap, '00004'), @type_lap, 'HP EliteBook 850 G8', '5CG1284XYZ', 'HP', @sup_cntt,
   DATE_SUB(@today, INTERVAL 1 MONTH), @org_hq_adm,
   '{"cpu": "Intel Core i7-1165G7", "ram": 16, "storage": 512, "os": "WINDOWS", "screen": 15.6}', NULL,
   'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t1, @t1),
  ('00000000-0000-7000-8000-00000d000905', CONCAT(@lap, '00005'), @type_lap, 'HP EliteBook 840 G10', '5CG3241KQ7', 'HP', @sup_cntt,
   DATE_ADD(@today, INTERVAL 30 MONTH), @org_hq_adm,
   '{"cpu": "Intel Core i5-1335U", "ram": 16, "storage": 512, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t1, @t1),
  ('00000000-0000-7000-8000-00000d000906', CONCAT(@lap, '00006'), @type_lap, 'HP EliteBook 840 G10', '5CG3241KQ8', 'HP', @sup_cntt,
   DATE_ADD(@today, INTERVAL 30 MONTH), @org_hq_adm,
   '{"cpu": "Intel Core i5-1335U", "ram": 16, "storage": 512, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t1, @t1),
  ('00000000-0000-7000-8000-00000d000907', CONCAT(@lap, '00007'), @type_lap, 'Lenovo ThinkPad T14 Gen 4', 'PF4ABX12', 'Lenovo', @sup_cntt,
   DATE_ADD(@today, INTERVAL 24 MONTH), @org_hq_adm,
   '{"cpu": "Intel Core i7-1355U", "ram": 32, "storage": 1024, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t1, @t1),
  ('00000000-0000-7000-8000-00000d000908', CONCAT(@lap, '00008'), @type_lap, 'Lenovo ThinkPad T14 Gen 4', 'PF4ABX13', 'Lenovo', @sup_cntt,
   DATE_ADD(@today, INTERVAL 24 MONTH), @org_hq_adm,
   '{"cpu": "Intel Core i7-1355U", "ram": 32, "storage": 1024, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t1, @t1),
  -- Đợt 2 - Phòng Kỹ thuật HN (nv.an thấy theo phạm vi DEPARTMENT, gồm cả Tổ Hạ tầng)
  ('00000000-0000-7000-8000-00000d000909', CONCAT(@lap, '00009'), @type_lap, 'Dell Latitude 7440', '6K8PQ91', 'Dell', @sup_cntt,
   DATE_ADD(@today, INTERVAL 24 MONTH), @org_hn_kt,
   '{"cpu": "Intel Core i7-1365U", "ram": 32, "storage": 1024, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t2, @t2),
  ('00000000-0000-7000-8000-00000d000910', CONCAT(@lap, '00010'), @type_lap, 'MacBook Pro 14 M3 Pro', 'C02ZK1ABMD6T', 'Apple', @sup_cntt,
   DATE_ADD(@today, INTERVAL 12 MONTH), @org_hn_kt,
   '{"cpu": "Apple M3 Pro", "ram": 18, "storage": 512, "os": "MACOS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t2, @t2),
  ('00000000-0000-7000-8000-00000d000911', CONCAT(@lap, '00011'), @type_lap, 'MacBook Pro 14 M3 Pro', 'C02ZK1ABMD6V', 'Apple', @sup_cntt,
   DATE_ADD(@today, INTERVAL 12 MONTH), @org_hn_kt,
   '{"cpu": "Apple M3 Pro", "ram": 18, "storage": 512, "os": "MACOS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t2, @t2),
  ('00000000-0000-7000-8000-00000d000912', CONCAT(@lap, '00012'), @type_lap, 'MacBook Air 13 M2', 'C02YH2CDQ6L4', 'Apple', @sup_cntt,
   DATE_ADD(@today, INTERVAL 6 MONTH), @org_hn_kt,
   '{"cpu": "Apple M2", "ram": 16, "storage": 512, "os": "MACOS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t2, @t2),
  ('00000000-0000-7000-8000-00000d000913', CONCAT(@lap, '00013'), @type_lap, 'Lenovo ThinkPad X1 Carbon Gen 11', 'PF4CDE45', 'Lenovo', @sup_cntt,
   DATE_ADD(@today, INTERVAL 24 MONTH), @org_hn_kt,
   '{"cpu": "Intel Core i7-1365U", "ram": 16, "storage": 512, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t2, @t2),
  ('00000000-0000-7000-8000-00000d000914', CONCAT(@lap, '00014'), @type_lap, 'Dell Latitude 5440', '7G3HJ55', 'Dell', @sup_cntt,
   DATE_ADD(@today, INTERVAL 18 MONTH), @org_hn_kt_ht,
   '{"cpu": "Intel Core i5-1345U", "ram": 16, "storage": 512, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t2, @t2),
  -- Đợt 2 - Phòng Kế toán HN
  ('00000000-0000-7000-8000-00000d000915', CONCAT(@lap, '00015'), @type_lap, 'HP ProBook 450 G10', '5CD3310AB1', 'HP', @sup_cntt,
   DATE_ADD(@today, INTERVAL 12 MONTH), @org_hn_ktoan,
   '{"cpu": "Intel Core i5-1335U", "ram": 8, "storage": 512, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t2, @t2),
  ('00000000-0000-7000-8000-00000d000916', CONCAT(@lap, '00016'), @type_lap, 'HP ProBook 450 G10', '5CD3310AB2', 'HP', @sup_cntt,
   DATE_ADD(@today, INTERVAL 12 MONTH), @org_hn_ktoan,
   '{"cpu": "Intel Core i5-1335U", "ram": 8, "storage": 512, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t2, @t2),
  ('00000000-0000-7000-8000-00000d000917', CONCAT(@lap, '00017'), @type_lap, 'HP ProBook 450 G10', '5CD3310AB3', 'HP', @sup_cntt,
   DATE_ADD(@today, INTERVAL 12 MONTH), @org_hn_ktoan,
   '{"cpu": "Intel Core i5-1335U", "ram": 8, "storage": 512, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t2, @t2),
  -- Đợt 3 - Ban giám đốc / Ban Tổng giám đốc HN
  ('00000000-0000-7000-8000-00000d000918', CONCAT(@lap, '00018'), @type_lap, 'Lenovo ThinkPad X1 Carbon Gen 11', 'PF4CDE46', 'Lenovo', @sup_cntt,
   DATE_ADD(@today, INTERVAL 24 MONTH), @org_hn_bgd,
   '{"cpu": "Intel Core i7-1365U", "ram": 32, "storage": 1024, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t3, @t3),
  ('00000000-0000-7000-8000-00000d000919', CONCAT(@lap, '00019'), @type_lap, 'MacBook Air 15 M3', 'C02ZL3EFR2T1', 'Apple', @sup_cntt,
   DATE_ADD(@today, INTERVAL 12 MONTH), @org_hn_bgd,
   '{"cpu": "Apple M3", "ram": 16, "storage": 512, "os": "MACOS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t3, @t3),
  ('00000000-0000-7000-8000-00000d000920', CONCAT(@lap, '00020'), @type_lap, 'MacBook Pro 16 M3 Max', 'C02ZM4GHX1Y9', 'Apple', @sup_cntt,
   DATE_ADD(@today, INTERVAL 12 MONTH), @org_hn_btgd,
   '{"cpu": "Apple M3 Max", "ram": 36, "storage": 1024, "os": "MACOS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t3, @t3),
  ('00000000-0000-7000-8000-00000d000921', CONCAT(@lap, '00021'), @type_lap, 'Dell Latitude 9440 2-in-1', '2B5CD77', 'Dell', @sup_cntt,
   DATE_ADD(@today, INTERVAL 36 MONTH), @org_hn_btgd,
   '{"cpu": "Intel Core i7-1365U", "ram": 32, "storage": 1024, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t3, @t3),
  -- Đợt 4 - Chi nhánh HCM: người HN mở URL các tài sản này -> 404
  ('00000000-0000-7000-8000-00000d000922', CONCAT(@lap, '00022'), @type_lap, 'Dell Latitude 5440', '4D9EF88', 'Dell', @sup_cntt,
   DATE_ADD(@today, INTERVAL 18 MONTH), @org_hcm_kd,
   '{"cpu": "Intel Core i5-1345U", "ram": 16, "storage": 512, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t4, @t4),
  ('00000000-0000-7000-8000-00000d000923', CONCAT(@lap, '00023'), @type_lap, 'Dell Latitude 5440', '4D9EF89', 'Dell', @sup_cntt,
   DATE_ADD(@today, INTERVAL 18 MONTH), @org_hcm_kd,
   '{"cpu": "Intel Core i5-1345U", "ram": 16, "storage": 512, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t4, @t4),
  ('00000000-0000-7000-8000-00000d000924', CONCAT(@lap, '00024'), @type_lap, 'HP EliteBook 840 G10', '5CG3241KR1', 'HP', @sup_cntt,
   DATE_ADD(@today, INTERVAL 30 MONTH), @org_hcm_kd,
   '{"cpu": "Intel Core i5-1335U", "ram": 16, "storage": 512, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t4, @t4),
  ('00000000-0000-7000-8000-00000d000925', CONCAT(@lap, '00025'), @type_lap, 'Lenovo ThinkPad T14 Gen 4', 'PF4ABX20', 'Lenovo', @sup_cntt,
   DATE_ADD(@today, INTERVAL 24 MONTH), @org_hcm_bgd,
   '{"cpu": "Intel Core i7-1355U", "ram": 32, "storage": 1024, "os": "WINDOWS"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t4, @t4),

  -- Màn hình
  ('00000000-0000-7000-8000-00000d000926', CONCAT(@mon, '00001'), @type_mon, 'Dell P2422H 24 inch', 'CN0D9X3K', 'Dell', @sup_cntt,
   DATE_ADD(@today, INTERVAL 24 MONTH), @org_hq_adm,
   '{"size": 24, "resolution": "FHD", "ports": "HDMI, DisplayPort, USB-A"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t1, @t1),
  ('00000000-0000-7000-8000-00000d000927', CONCAT(@mon, '00002'), @type_mon, 'LG 27UL500-W', '205NTAB1C234', 'LG', @sup_cntt,
   DATE_ADD(@today, INTERVAL 12 MONTH), @org_hn_kt,
   '{"size": 27, "resolution": "UHD", "ports": "HDMI x2, DisplayPort"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t2, @t2),
  -- Gắn nhà cung cấp INACTIVE - giữ nguyên vẫn lưu được, đổi sang nhà cung cấp đó thì không
  ('00000000-0000-7000-8000-00000d000928', CONCAT(@mon, '00003'), @type_mon, 'Samsung S24C310 24 inch', '0H7RHNAT5001', 'Samsung', @sup_an_khang,
   DATE_ADD(@today, INTERVAL 6 MONTH), @org_hn_kt,
   '{"size": 24, "resolution": "FHD", "ports": "HDMI, VGA"}', 'Nhà cung cấp đã ngừng hợp tác', 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t2, @t2),
  ('00000000-0000-7000-8000-00000d000929', CONCAT(@mon, '00004'), @type_mon, 'Dell S2722DC 27 inch', 'CN0K8V2L', 'Dell', @sup_cntt,
   DATE_ADD(@today, INTERVAL 24 MONTH), @org_hcm_kd,
   '{"size": 27, "resolution": "QHD", "ports": "USB-C, HDMI"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t4, @t4),

  -- Server - Tổ Hạ tầng HN; SRV-00002 có hạn hỗ trợ trong 30 ngày tới (widget "Sắp đến hạn" phase 9)
  ('00000000-0000-7000-8000-00000d000930', CONCAT(@srv, '00001'), @type_srv, 'Dell PowerEdge R750', '9XK2PQ3', 'Dell', @sup_cntt,
   DATE_ADD(@today, INTERVAL 36 MONTH), @org_hn_kt_ht,
   JSON_OBJECT('cpu_count', 2, 'ram', 256, 'storage', 7.68, 'rack_position', 'Rack A1 - U10-U11',
               'support_expiry', DATE_FORMAT(DATE_ADD(@today, INTERVAL 11 MONTH), '%Y-%m-%d')),
   NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t1, @t1),
  ('00000000-0000-7000-8000-00000d000931', CONCAT(@srv, '00002'), @type_srv, 'HPE ProLiant DL380 Gen10', 'CZJ1230ABC', 'HPE', @sup_cntt,
   DATE_SUB(@today, INTERVAL 3 MONTH), @org_hn_kt_ht,
   JSON_OBJECT('cpu_count', 2, 'ram', 128, 'storage', 3.84, 'rack_position', 'Rack A1 - U14-U15',
               'support_expiry', DATE_FORMAT(DATE_ADD(@today, INTERVAL 25 DAY), '%Y-%m-%d')),
   'Hết bảo hành, đang gia hạn gói hỗ trợ', 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t1, @t1),

  -- Máy chiếu
  ('00000000-0000-7000-8000-00000d000932', CONCAT(@prj, '00001'), @type_prj, 'Epson EB-X51', 'X5JK1234567', 'Epson', @sup_cntt,
   DATE_ADD(@today, INTERVAL 12 MONTH), @org_hq_adm,
   '{"brightness": 3800, "resolution": "XGA"}', 'Đặt tại phòng họp tầng 3', 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t2, @t2),
  ('00000000-0000-7000-8000-00000d000933', CONCAT(@prj, '00002'), @type_prj, 'BenQ MW560', 'PD2B01234ABC', 'BenQ', @sup_cntt,
   DATE_ADD(@today, INTERVAL 18 MONTH), @org_hcm_kd,
   '{"brightness": 4000, "resolution": "WXGA"}', NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t4, @t4),

  -- Xe ô tô - serial là số VIN; CAR-00001 có hạn đăng kiểm trong 30 ngày tới
  ('00000000-0000-7000-8000-00000d000934', CONCAT(@car, '00001'), @type_car, 'Toyota Fortuner 2.7AT', 'MR0HA3CD5N0123456', 'Toyota', @sup_oto,
   DATE_ADD(@today, INTERVAL 12 MONTH), @org_hq_adm,
   JSON_OBJECT('plate_number', '30K-123.45', 'chassis_number', 'MR0HA3CD5N0123456', 'seats', 7,
               'registration_expiry', DATE_FORMAT(DATE_ADD(@today, INTERVAL 20 DAY), '%Y-%m-%d'),
               'insurance_expiry', DATE_FORMAT(DATE_ADD(@today, INTERVAL 5 MONTH), '%Y-%m-%d')),
   NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t1, @t1),
  ('00000000-0000-7000-8000-00000d000935', CONCAT(@car, '00002'), @type_car, 'Toyota Innova Cross 2.0', 'MHFGB8EM2P0234567', 'Toyota', @sup_oto,
   DATE_ADD(@today, INTERVAL 30 MONTH), @org_hcm_bgd,
   JSON_OBJECT('plate_number', '51K-678.90', 'chassis_number', 'MHFGB8EM2P0234567', 'seats', 7,
               'registration_expiry', DATE_FORMAT(DATE_ADD(@today, INTERVAL 8 MONTH), '%Y-%m-%d'),
               'insurance_expiry', DATE_FORMAT(DATE_ADD(@today, INTERVAL 10 MONTH), '%Y-%m-%d')),
   NULL, 'AVAILABLE', @u_qlts_giang, @u_qlts_giang, @t3, @t3);

-- ---------------------------------------------------------------------
-- 2. Lô - khai sinh: toàn bộ số lượng sẵn sàng, ba bộ đếm còn lại 0; tên đã trim
-- ---------------------------------------------------------------------
INSERT INTO asset_batches (id, code, asset_type_id, name, quantity, available_quantity, maintenance_quantity,
                           recalled_quantity, disposed_quantity, supplier_id, managing_unit_id, location,
                           attributes_json, technical_note, created_by, updated_by, created_at, updated_at)
VALUES
  -- Hai lần mua cùng tên -> hai lô, một nhóm
  ('00000000-0000-7000-8000-00000d001001', CONCAT(@chair, '0001'), @type_chair, 'Ghế xoay Hòa Phát SG-550', 40, 40, 0, 0, 0,
   @sup_noi_that, @org_hq_adm, 'Kho tầng 1 - Trụ sở Hà Nội',
   '{"material": "MESH", "color": "Đen", "has_armrest": true}', NULL, @u_qlts_giang, @u_qlts_giang, @t1, @t1),
  ('00000000-0000-7000-8000-00000d001002', CONCAT(@chair, '0002'), @type_chair, 'Ghế xoay Hòa Phát SG-550', 25, 25, 0, 0, 0,
   @sup_noi_that, @org_hq_adm, 'Kho tầng 1 - Trụ sở Hà Nội',
   '{"material": "MESH", "color": "Đen", "has_armrest": true}', 'Mua bổ sung đợt 2', @u_qlts_giang, @u_qlts_giang, @t3, @t3),
  -- Cùng tên nhưng gõ chữ thường: vẫn gộp chung nhóm theo collation _ci
  ('00000000-0000-7000-8000-00000d001003', CONCAT(@chair, '0003'), @type_chair, 'ghế xoay hòa phát sg-550', 10, 10, 0, 0, 0,
   @sup_noi_that, @org_hn_kt, 'Phòng Kỹ thuật - tầng 4',
   '{"material": "MESH", "color": "Đen", "has_armrest": true}', NULL, @u_qlts_giang, @u_qlts_giang, @t3, @t3),
  -- Chi nhánh HCM - nhóm khác, ngoài phạm vi người HN
  ('00000000-0000-7000-8000-00000d001004', CONCAT(@chair, '0004'), @type_chair, 'Ghế lưới Hòa Phát GL-308', 15, 15, 0, 0, 0,
   @sup_noi_that, @org_hcm_kd, 'Kho Chi nhánh HCM',
   '{"material": "MESH", "color": "Xám", "has_armrest": false}', NULL, @u_qlts_giang, @u_qlts_giang, @t4, @t4),
  ('00000000-0000-7000-8000-00000d001005', CONCAT(@mouse, '0001'), @type_mouse, 'Chuột Logitech M331 Silent', 50, 50, 0, 0, 0,
   @sup_cntt, @org_hq_adm, 'Kho tầng 1 - Trụ sở Hà Nội',
   '{"connection": "WIRELESS"}', NULL, @u_qlts_giang, @u_qlts_giang, @t2, @t2),
  ('00000000-0000-7000-8000-00000d001006', CONCAT(@mouse, '0002'), @type_mouse, 'Chuột Logitech B100', 30, 30, 0, 0, 0,
   @sup_cntt, @org_hcm_kd, 'Kho Chi nhánh HCM',
   '{"connection": "WIRED"}', NULL, @u_qlts_giang, @u_qlts_giang, @t4, @t4);

-- ---------------------------------------------------------------------
-- 3. Dòng khai sinh T01 (NULL -> AVAILABLE) - dựng từ chính dòng tài sản / lô để luôn khớp số lượng, thời điểm
--    Id T01 = cùng NN với tài sản (nhóm 11) / lô (nhóm 12); chỉ lấy dải UUID demo
-- ---------------------------------------------------------------------
INSERT INTO asset_movements (id, asset_id, batch_id, event_type, from_status, to_status, quantity, created_by, created_at)
SELECT CONCAT('00000000-0000-7000-8000-00000d0011', RIGHT(CAST(a.id AS CHAR), 2)),
       a.id, NULL, 'T01', NULL, 'AVAILABLE', 1, a.created_by, a.created_at
FROM assets a
WHERE CAST(a.id AS CHAR) LIKE '00000000-0000-7000-8000-00000d0009%';

INSERT INTO asset_movements (id, asset_id, batch_id, event_type, from_status, to_status, quantity, created_by, created_at)
SELECT CONCAT('00000000-0000-7000-8000-00000d0012', RIGHT(CAST(b.id AS CHAR), 2)),
       NULL, b.id, 'T01', NULL, 'AVAILABLE', b.quantity, b.created_by, b.created_at
FROM asset_batches b
WHERE CAST(b.id AS CHAR) LIKE '00000000-0000-7000-8000-00000d0010%';

-- ---------------------------------------------------------------------
-- 4. Bộ đếm mã - next_value = số lớn nhất đã dùng trong năm + 1, tính từ dữ liệu ở trên
--    (lần nhập kế tiếp ra LAP-<năm>-00026; xóa nhập nhầm không lùi bộ đếm)
-- ---------------------------------------------------------------------
INSERT INTO code_sequences (id, sequence_key, next_value, updated_at)
SELECT CONCAT('00000000-0000-7000-8000-00000d0013', LPAD(ROW_NUMBER() OVER (ORDER BY s.seq_key), 2, '0')),
       s.seq_key, s.seq_next, @now
FROM (
       SELECT CONCAT('ASSET:', t.code, ':', @year) AS seq_key,
              MAX(CAST(SUBSTRING_INDEX(a.code, '-', -1) AS UNSIGNED)) + 1 AS seq_next
       FROM assets a
              JOIN asset_types t ON t.id = a.asset_type_id
       WHERE a.code LIKE CONCAT(t.code, '-', @year, '-%')
       GROUP BY t.code
       UNION ALL
       SELECT CONCAT('BATCH:', t.code, ':', @year),
              MAX(CAST(SUBSTRING_INDEX(b.code, '-', -1) AS UNSIGNED)) + 1
       FROM asset_batches b
              JOIN asset_types t ON t.id = b.asset_type_id
       WHERE b.code LIKE CONCAT(t.code, '-L', @year, '-%')
       GROUP BY t.code
     ) s;
