package com.training.assetmanagement.asset.domain;

import com.training.assetmanagement.organization.domain.OrgUnitType;
import com.training.assetmanagement.shared.web.CodeFormat;
import com.training.assetmanagement.shared.web.FinanceFormat;

import java.util.Set;

// Giới hạn trường tài sản / lô - khớp cột V3
public final class AssetFieldFormat {

    public static final int NAME_MAX_LENGTH = CodeFormat.NAME_MAX_LENGTH;
    public static final int SERIAL_MAX_LENGTH = 100;
    public static final int MANUFACTURER_MAX_LENGTH = 255;
    public static final int LOCATION_MAX_LENGTH = 255;
    public static final int NOTE_MAX_LENGTH = CodeFormat.DESCRIPTION_MAX_LENGTH;
    // Trần chặn gõ nhầm số lượng lô
    public static final int BATCH_QUANTITY_MAX = 1_000_000;
    // Tài sản cá biệt luôn một chiếc (T01 quantity = 1)
    public static final int SINGLE_UNIT = 1;
    // Không nhập thẳng vào COMPANY
    public static final Set<OrgUnitType> MANAGING_UNIT_TYPES = Set.of(OrgUnitType.BRANCH, OrgUnitType.DEPARTMENT);

    // Nhóm [TC] - nguồn chung ở FinanceFormat
    public static final long MONEY_MAX = FinanceFormat.MONEY_MAX;
    public static final long UNIT_COST_MAX = FinanceFormat.UNIT_COST_MAX;
    public static final int DEPRECIATION_MONTHS_MAX = FinanceFormat.DEPRECIATION_MONTHS_MAX;
    public static final int INVOICE_NUMBER_MAX_LENGTH = FinanceFormat.INVOICE_NUMBER_MAX_LENGTH;

    private AssetFieldFormat() {}
}
