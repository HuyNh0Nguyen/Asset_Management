-- =====================================================================
-- V9 (db/demo) — Dữ liệu demo: loại tài sản, định nghĩa thuộc tính, nhà cung cấp
-- Chỉ nạp khi app.seed-demo=true (DemoSeedFlywayCustomizer)
-- UUID demo: 00000000-0000-7000-8000-00000d00GGNN
--   06 loại tài sản · 07 định nghĩa thuộc tính · 08 nhà cung cấp
-- Bổ sung: thuộc tính MON / PRJ, LAP.screen INACTIVE, loại FAX INACTIVE, 1 nhà cung cấp INACTIVE
-- =====================================================================

SET @now = NOW(6);
SET @u_qlts_giang = '00000000-0000-7000-8000-00000d000407';

SET @type_lap   = '00000000-0000-7000-8000-00000d000601';
SET @type_mon   = '00000000-0000-7000-8000-00000d000602';
SET @type_srv   = '00000000-0000-7000-8000-00000d000603';
SET @type_prj   = '00000000-0000-7000-8000-00000d000604';
SET @type_car   = '00000000-0000-7000-8000-00000d000605';
SET @type_chair = '00000000-0000-7000-8000-00000d000606';
SET @type_mouse = '00000000-0000-7000-8000-00000d000607';
SET @type_fax   = '00000000-0000-7000-8000-00000d000608';

-- ---------------------------------------------------------------------
-- 1. Loại tài sản
-- ---------------------------------------------------------------------
INSERT INTO asset_types (id, code, name, description, tracking_mode, reference_unit_price, default_depreciation_months,
                         status, created_by, updated_by, created_at, updated_at)
VALUES (@type_lap,   'LAP',   'Laptop văn phòng',      'Máy tính xách tay cấp cho nhân viên văn phòng', 'SERIAL',   15000000,  36,  'ACTIVE',   @u_qlts_giang, @u_qlts_giang, @now, @now),
       (@type_mon,   'MON',   'Màn hình',              NULL,                                            'SERIAL',   4000000,   36,  'ACTIVE',   @u_qlts_giang, @u_qlts_giang, @now, @now),
       (@type_srv,   'SRV',   'Server',                'Máy chủ đặt tại phòng máy',                     'SERIAL',   80000000,  60,  'ACTIVE',   @u_qlts_giang, @u_qlts_giang, @now, @now),
       (@type_prj,   'PRJ',   'Máy chiếu',             NULL,                                            'SERIAL',   12000000,  36,  'ACTIVE',   @u_qlts_giang, @u_qlts_giang, @now, @now),
       (@type_car,   'CAR',   'Xe ô tô 7 chỗ',         'Xe công vụ',                                    'SERIAL',   900000000, 120, 'ACTIVE',   @u_qlts_giang, @u_qlts_giang, @now, @now),
       (@type_chair, 'CHAIR', 'Ghế văn phòng',         NULL,                                            'QUANTITY', 1200000,   24,  'ACTIVE',   @u_qlts_giang, @u_qlts_giang, @now, @now),
       (@type_mouse, 'MOUSE', 'Chuột máy tính',        NULL,                                            'QUANTITY', 200000,    12,  'ACTIVE',   @u_qlts_giang, @u_qlts_giang, @now, @now),
       -- Ngừng dùng, chưa có tài sản: minh họa ngừng dùng và xóa được
       (@type_fax,   'FAX',   'Máy fax',               'Đã thay bằng email',                            'SERIAL',   NULL,      NULL, 'INACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now);

-- ---------------------------------------------------------------------
-- 2. Định nghĩa thuộc tính — options_json chỉ ở SELECT, measure_unit chỉ ở NUMBER, theo dõi hạn chỉ ở DATE
-- ---------------------------------------------------------------------
INSERT INTO attribute_definitions (id, asset_type_id, code, label, data_type, is_required, measure_unit, options_json,
                                   is_deadline_tracked, display_order, status, created_by, updated_by, created_at, updated_at)
VALUES
  -- Laptop
  ('00000000-0000-7000-8000-00000d000701', @type_lap, 'cpu',     'CPU',                 'TEXT',   TRUE,  NULL,   NULL, FALSE, 10, 'ACTIVE',   @u_qlts_giang, @u_qlts_giang, @now, @now),
  ('00000000-0000-7000-8000-00000d000702', @type_lap, 'ram',     'RAM',                 'NUMBER', TRUE,  'GB',   NULL, FALSE, 20, 'ACTIVE',   @u_qlts_giang, @u_qlts_giang, @now, @now),
  ('00000000-0000-7000-8000-00000d000703', @type_lap, 'storage', 'Ổ cứng',              'NUMBER', FALSE, 'GB',   NULL, FALSE, 30, 'ACTIVE',   @u_qlts_giang, @u_qlts_giang, @now, @now),
  ('00000000-0000-7000-8000-00000d000704', @type_lap, 'os',      'Hệ điều hành',        'SELECT', FALSE, NULL,
   '[{"code":"WINDOWS","label":"Windows"},{"code":"MACOS","label":"macOS"},{"code":"LINUX","label":"Linux"}]', FALSE, 40, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  -- Ngừng dùng: form không còn ô, giá trị cũ vẫn xem được
  ('00000000-0000-7000-8000-00000d000705', @type_lap, 'screen',  'Kích thước màn hình', 'NUMBER', FALSE, 'inch', NULL, FALSE, 50, 'INACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  -- Màn hình
  ('00000000-0000-7000-8000-00000d000706', @type_mon, 'size',       'Kích thước',   'NUMBER', TRUE,  'inch', NULL, FALSE, 10, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  ('00000000-0000-7000-8000-00000d000707', @type_mon, 'resolution', 'Độ phân giải', 'SELECT', FALSE, NULL,
   '[{"code":"FHD","label":"Full HD (1920×1080)"},{"code":"QHD","label":"QHD (2560×1440)"},{"code":"UHD","label":"4K UHD (3840×2160)"}]', FALSE, 20, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  ('00000000-0000-7000-8000-00000d000708', @type_mon, 'ports',      'Cổng kết nối', 'TEXT',   FALSE, NULL,   NULL, FALSE, 30, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  -- Server
  ('00000000-0000-7000-8000-00000d000709', @type_srv, 'cpu_count',      'Số CPU',              'NUMBER', FALSE, NULL, NULL, FALSE, 10, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  ('00000000-0000-7000-8000-00000d000710', @type_srv, 'ram',            'RAM',                 'NUMBER', FALSE, 'GB', NULL, FALSE, 20, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  ('00000000-0000-7000-8000-00000d000711', @type_srv, 'storage',        'Dung lượng lưu trữ',  'NUMBER', FALSE, 'TB', NULL, FALSE, 30, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  ('00000000-0000-7000-8000-00000d000712', @type_srv, 'rack_position',  'Vị trí rack',         'TEXT',   FALSE, NULL, NULL, FALSE, 40, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  ('00000000-0000-7000-8000-00000d000713', @type_srv, 'support_expiry', 'Hạn hỗ trợ kỹ thuật', 'DATE',   FALSE, NULL, NULL, TRUE,  50, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  -- Máy chiếu
  ('00000000-0000-7000-8000-00000d000714', @type_prj, 'brightness', 'Độ sáng',      'NUMBER', FALSE, 'lumen', NULL, FALSE, 10, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  ('00000000-0000-7000-8000-00000d000715', @type_prj, 'resolution', 'Độ phân giải', 'SELECT', FALSE, NULL,
   '[{"code":"XGA","label":"XGA (1024×768)"},{"code":"WXGA","label":"WXGA (1280×800)"},{"code":"FHD","label":"Full HD (1920×1080)"}]', FALSE, 20, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  -- Xe ô tô
  ('00000000-0000-7000-8000-00000d000716', @type_car, 'plate_number',        'Biển số',       'TEXT',   TRUE,  NULL, NULL, FALSE, 10, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  ('00000000-0000-7000-8000-00000d000717', @type_car, 'chassis_number',      'Số khung',      'TEXT',   FALSE, NULL, NULL, FALSE, 20, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  ('00000000-0000-7000-8000-00000d000718', @type_car, 'seats',               'Số chỗ ngồi',   'NUMBER', FALSE, NULL, NULL, FALSE, 30, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  ('00000000-0000-7000-8000-00000d000719', @type_car, 'registration_expiry', 'Hạn đăng kiểm', 'DATE',   FALSE, NULL, NULL, TRUE,  40, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  ('00000000-0000-7000-8000-00000d000720', @type_car, 'insurance_expiry',    'Hạn bảo hiểm',  'DATE',   FALSE, NULL, NULL, TRUE,  50, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  -- Ghế văn phòng
  ('00000000-0000-7000-8000-00000d000721', @type_chair, 'material', 'Chất liệu', 'SELECT', FALSE, NULL,
   '[{"code":"MESH","label":"Lưới"},{"code":"LEATHER","label":"Da"},{"code":"FABRIC","label":"Nỉ"}]', FALSE, 10, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  ('00000000-0000-7000-8000-00000d000722', @type_chair, 'color',       'Màu sắc',    'TEXT',    FALSE, NULL, NULL, FALSE, 20, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  ('00000000-0000-7000-8000-00000d000723', @type_chair, 'has_armrest', 'Có tay vịn', 'BOOLEAN', FALSE, NULL, NULL, FALSE, 30, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now),
  -- Chuột máy tính
  ('00000000-0000-7000-8000-00000d000724', @type_mouse, 'connection', 'Kiểu kết nối', 'SELECT', FALSE, NULL,
   '[{"code":"WIRED","label":"Có dây"},{"code":"WIRELESS","label":"Không dây"}]', FALSE, 10, 'ACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now);

-- ---------------------------------------------------------------------
-- 3. Nhà cung cấp — 3 ACTIVE + 1 INACTIVE (vắng khỏi bộ chọn khi ghi, vẫn hiện trong bộ lọc)
-- ---------------------------------------------------------------------
INSERT INTO suppliers (id, code, name, tax_code, contact_name, phone_number, email, address, status,
                       created_by, updated_by, created_at, updated_at)
VALUES ('00000000-0000-7000-8000-00000d000801', 'NCC_CNTT',     'Công ty TNHH Thiết bị CNTT Minh Phát',  '0101234567',     'Nguyễn Thu Trang', '0912345678', 'kinhdoanh@minhphat.example', 'Số 12 Duy Tân, Cầu Giấy, Hà Nội',               'ACTIVE',   @u_qlts_giang, @u_qlts_giang, @now, @now),
       ('00000000-0000-7000-8000-00000d000802', 'NCC_NOI_THAT', 'Công ty CP Nội thất Hòa Bình',          '0109876543',     'Trần Quốc Huy',    '0987654321', 'sales@hoabinh.example',      'KCN Quang Minh, Mê Linh, Hà Nội',               'ACTIVE',   @u_qlts_giang, @u_qlts_giang, @now, @now),
       ('00000000-0000-7000-8000-00000d000803', 'NCC_OTO',      'Công ty TNHH Ô tô Sao Việt',            '0301122334-001', 'Lê Minh Tuấn',     '0903111222', 'dichvu@saoviet.example',     'Số 88 Nguyễn Văn Linh, Quận 7, TP. Hồ Chí Minh', 'ACTIVE',   @u_qlts_giang, @u_qlts_giang, @now, @now),
       ('00000000-0000-7000-8000-00000d000804', 'NCC_AN_KHANG', 'Công ty TNHH Văn phòng phẩm An Khang',  '0105566778',     NULL,               NULL,         NULL,                         'Số 5 Trần Hưng Đạo, Hoàn Kiếm, Hà Nội',         'INACTIVE', @u_qlts_giang, @u_qlts_giang, @now, @now);
