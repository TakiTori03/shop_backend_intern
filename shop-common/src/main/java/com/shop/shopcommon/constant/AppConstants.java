package com.shop.shopcommon.constant;

public interface AppConstants {

    String DEFAULT_LANGUAGE = "vi";
    String SYSTEM = "system";

    String BACKEND_PREFIX = "/api/v1";
    String PHONE_NUMBER = "^\\+?[0-9]{10,15}$";

    String FRONTEND_HOST = "http://localhost:3000";
    String BACKEND_HOST = "http://localhost:8088";

    String DEFAULT_PAGE_NUMBER = "1";
    String DEFAULT_PAGE_SIZE = "100";
    String DEFAULT_SORT = "id,desc";

    String DEFAULT_AVATAR = "1w1k3hefzsnfjaf";

    int DEFAULT_MAX_TOKEN_NUM = 3;

    String[] PUBLIC_API_PATH = {
            "/cloudinary-api/images/**",
            "/ws/**",
            "/client-api/products/**",
            "/client-api/reviews/**",
            "/client-api/categories/**",
            "/internal/seed/products"
    };

}
