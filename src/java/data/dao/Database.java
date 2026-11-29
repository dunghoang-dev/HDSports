package data.dao;

import data.impl.*;

public final class Database {
    private Database() {
    }

    private static final ChatCatalogDao CHAT_CATALOG = new ChatCatalogImpl();
    private static final CategoryDao CATEGORIES = new CategoryImpl();
    private static final BrandDao BRANDS = new BrandImpl();
    private static final ProductDao PRODUCTS = new ProductImpl();
    private static final ContentDao CONTENT = new ContentImpl();
    private static final UserDao USERS = new UserImpl();
    private static final OrderDao ORDERS = new OrderImpl();
    private static final CartDao CART = new CartImpl();
    private static final CouponDao COUPONS = new CouponImpl();
    // SỬA A1: DAO thống kê cho trang quản trị.
    private static final AdminStatsDao ADMIN_STATS = new AdminStatsImpl();
    private static final AdminProductDao ADMIN_PRODUCTS = new AdminProductImpl();
    // SỬA A4: DAO quản trị danh mục.
    private static final AdminCatalogDao ADMIN_CATALOG = new AdminCatalogImpl();

    public static ChatCatalogDao getChatCatalogDao() {
        return CHAT_CATALOG;
    }

    public static AdminCatalogDao getAdminCatalogDao() {
        return ADMIN_CATALOG;
    }

    public static CategoryDao getCategoryDao() {
        return CATEGORIES;
    }

    public static BrandDao getBrandDao() {
        return BRANDS;
    }

    public static ProductDao getProductDao() {
        return PRODUCTS;
    }

    public static ContentDao getContentDao() {
        return CONTENT;
    }

    public static UserDao getUserDao() {
        return USERS;
    }

    public static OrderDao getOrderDao() {
        return ORDERS;
    }

    public static CartDao getCartDao() {
        return CART;
    }

    public static AdminProductDao getAdminProductDao() {
        return ADMIN_PRODUCTS;
    }

    public static AdminStatsDao getAdminStatsDao() {
        return ADMIN_STATS;
    }

    public static CouponDao getCouponDao() {
        return COUPONS;
    }
}
