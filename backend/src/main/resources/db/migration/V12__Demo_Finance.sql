-- =====================================================================
-- V12 — Dữ liệu demo tài chính [TC]: nguyên giá / đơn giá, khấu hao, số hóa đơn
-- Chỉ nạp khi app.seed-demo=true (DemoSeedFlywayCustomizer); chạy SAU V11, chỉ UPDATE theo UUID
-- Bất biến:
--   - Đúng 2 tài sản original_cost IS NULL: LAP-00017 (Phòng Kế toán HN), LAP-00023 (HCM)
--   - MON-00003 có nguyên giá, thiếu ngày bắt đầu -> "Chưa đủ thông tin tài chính"
--   - LAP-00003 bắt đầu 40 tháng trước, 36 tháng -> đã khấu hao hết
--   - Mọi lô có unit_cost, depreciation_start_date = DATE(created_at)
--   - Số tháng = số tháng mặc định của loại ở V9; thỏa CHECK của V3
-- =====================================================================

SET @today = CURDATE();
SET @year = YEAR(@today);

-- ---------------------------------------------------------------------
-- 1. Tài sản cá biệt - ngày bắt đầu = ngày nhập, số tháng = mặc định của loại
-- ---------------------------------------------------------------------
UPDATE assets a
  JOIN asset_types t ON t.id = a.asset_type_id
  JOIN (
  -- Đợt 1 - kho chung Phòng Hành chính (laptop + màn hình)
  SELECT '00000000-0000-7000-8000-00000d000901' AS asset_id, 24500000 AS cost, CONCAT('HD-', @year, '-0001') AS invoice
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000902', 24500000, CONCAT('HD-', @year, '-0001')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000903', 18200000, CONCAT('HD-', @year, '-0001')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000904', 26400000, CONCAT('HD-', @year, '-0001')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000905', 27900000, CONCAT('HD-', @year, '-0001')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000906', 27900000, CONCAT('HD-', @year, '-0001')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000907', 29500000, CONCAT('HD-', @year, '-0001')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000908', 29500000, CONCAT('HD-', @year, '-0001')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000926', 4850000,  CONCAT('HD-', @year, '-0001')
  -- Đợt 1 - server, xe công vụ
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000930', 318000000, CONCAT('HD-', @year, '-0002')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000931', 214500000, CONCAT('HD-', @year, '-0002')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000934', 1265000000, CONCAT('HD-', @year, '-0003')
  -- Đợt 2 - Phòng Kỹ thuật HN (laptop, màn hình, máy chiếu)
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000909', 35800000, CONCAT('HD-', @year, '-0004')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000910', 49990000, CONCAT('HD-', @year, '-0004')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000911', 49990000, CONCAT('HD-', @year, '-0004')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000912', 24990000, CONCAT('HD-', @year, '-0004')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000913', 42500000, CONCAT('HD-', @year, '-0004')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000914', 24500000, CONCAT('HD-', @year, '-0004')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000927', 7290000,  CONCAT('HD-', @year, '-0004')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000928', 3150000,  CONCAT('HD-', @year, '-0004')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000932', 11490000, CONCAT('HD-', @year, '-0004')
  -- Đợt 2 - Phòng Kế toán HN: LAP-00017 cố ý chưa ghi nhận
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000915', 18900000, CONCAT('HD-', @year, '-0005')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000916', 18900000, CONCAT('HD-', @year, '-0005')
  -- Đợt 3 - Ban giám đốc / Ban Tổng giám đốc HN, xe HCM
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000918', 42500000, CONCAT('HD-', @year, '-0006')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000919', 32990000, CONCAT('HD-', @year, '-0006')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000920', 89990000, CONCAT('HD-', @year, '-0006')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000921', 52000000, CONCAT('HD-', @year, '-0006')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000935', 1005000000, CONCAT('HD-', @year, '-0007')
  -- Đợt 4 - Chi nhánh HCM: LAP-00023 cố ý chưa ghi nhận
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000922', 24500000, CONCAT('HD-', @year, '-0008')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000924', 27900000, CONCAT('HD-', @year, '-0008')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000925', 29500000, CONCAT('HD-', @year, '-0008')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000929', 8590000,  CONCAT('HD-', @year, '-0008')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d000933', 13890000, CONCAT('HD-', @year, '-0008')
  ) f ON f.asset_id = CAST(a.id AS CHAR)
  SET a.original_cost           = f.cost,
    a.depreciation_start_date = DATE(a.created_at),
    a.depreciation_months     = t.default_depreciation_months,
    a.invoice_number          = f.invoice;

-- ---------------------------------------------------------------------
-- 2. Máy cũ chuyển về kho: bắt đầu 40 tháng trước, 36 tháng -> chip "Đã khấu hao hết", lũy kế = nguyên giá
-- ---------------------------------------------------------------------
UPDATE assets
SET depreciation_start_date = DATE_SUB(@today, INTERVAL 40 MONTH),
    invoice_number          = CONCAT('HD-', @year - 3, '-0412')
WHERE CAST(id AS CHAR) = '00000000-0000-7000-8000-00000d000903';

-- ---------------------------------------------------------------------
-- 3. Có nguyên giá nhưng chưa khai ngày bắt đầu -> "Chưa đủ thông tin tài chính"
-- ---------------------------------------------------------------------
UPDATE assets
SET depreciation_start_date = NULL
WHERE CAST(id AS CHAR) = '00000000-0000-7000-8000-00000d000928';

-- ---------------------------------------------------------------------
-- 4. Lô - đơn giá, ngày bắt đầu = ngày nhập lô; ba lô "Ghế xoay Hòa Phát SG-550" (một nhóm) khác đơn giá
-- ---------------------------------------------------------------------
UPDATE asset_batches b
  JOIN asset_types t ON t.id = b.asset_type_id
  JOIN (
  SELECT '00000000-0000-7000-8000-00000d001001' AS batch_id, 1150000 AS cost, CONCAT('HD-', @year, '-0009') AS invoice
  UNION ALL SELECT '00000000-0000-7000-8000-00000d001002', 1290000, CONCAT('HD-', @year, '-0011')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d001003', 1220000, CONCAT('HD-', @year, '-0012')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d001004', 950000,  CONCAT('HD-', @year, '-0013')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d001005', 320000,  CONCAT('HD-', @year, '-0010')
  UNION ALL SELECT '00000000-0000-7000-8000-00000d001006', 110000,  CONCAT('HD-', @year, '-0014')
  ) f ON f.batch_id = CAST(b.id AS CHAR)
  SET b.unit_cost               = f.cost,
    b.depreciation_start_date = DATE(b.created_at),
    b.depreciation_months     = t.default_depreciation_months,
    b.invoice_number          = f.invoice;
