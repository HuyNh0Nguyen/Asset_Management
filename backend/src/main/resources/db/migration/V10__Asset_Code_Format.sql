-- =====================================================================
-- V10 — Sửa CHECK định dạng mã tài sản, lô, phiếu
-- CHECK của V3, V4 là ^[A-Z0-9_]+$ - không có '-' nên LAP-2026-00042 bị từ chối.
-- Mã loại cho phép '_' (ck_asset_types_code_format) nên mã tài sản và khóa dãy cũng nhận '_'.
-- Các bảng còn rỗng: không cần chuyển dữ liệu
-- =====================================================================

ALTER TABLE assets DROP CONSTRAINT ck_assets_code_format;
ALTER TABLE assets
  ADD CONSTRAINT ck_assets_code_format
    CHECK (CAST(code AS BINARY) REGEXP '^[A-Z0-9_]+-[0-9]{4}-[0-9]{5,}$');

ALTER TABLE asset_batches DROP CONSTRAINT ck_asset_batches_code_format;
ALTER TABLE asset_batches
  ADD CONSTRAINT ck_asset_batches_code_format
    CHECK (CAST(code AS BINARY) REGEXP '^[A-Z0-9_]+-L[0-9]{4}-[0-9]{4,}$');

-- Sửa luôn để GĐ6 không cần migration thứ hai
ALTER TABLE requests DROP CONSTRAINT ck_requests_code_format;
ALTER TABLE requests
  ADD CONSTRAINT ck_requests_code_format
    CHECK (CAST(code AS BINARY) REGEXP '^PDX-[0-9]{4}-[0-9]{4,}$');

-- Khóa dãy: mã loại có '_' (VD OFFICE_CHAIR) không còn bị CHECK chặn
ALTER TABLE code_sequences DROP CONSTRAINT ck_code_sequences_key_format;
ALTER TABLE code_sequences
  ADD CONSTRAINT ck_code_sequences_key_format
    CHECK (CAST(sequence_key AS BINARY) REGEXP '^((ASSET|BATCH):[A-Z0-9_]+:[0-9]{4}|REQUEST:[0-9]{4})$');
