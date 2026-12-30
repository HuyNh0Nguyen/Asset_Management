package com.training.assetmanagement.asset.web;

// Tên tham số query dùng chung hai controller - hằng String vì annotation chỉ nhận hằng lúc biên dịch
public final class AssetQueryParam {

    // Lặp: attr=<mã>:<EQ|CONTAINS>:<giá trị>, bắt buộc kèm assetTypeId
    public static final String ATTR = "attr";
    // [TC]: true | false - thiếu ASSET_FINANCE_VIEW -> 403
    public static final String FINANCE_RECORDED = "financeRecorded";

    private AssetQueryParam() {}
}
