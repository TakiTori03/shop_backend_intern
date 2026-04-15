package com.shop.shopcommon.constant;

public interface AppConstants {

    String DEFAULT_LANGUAGE = "en";
    String SYSTEM = "system";
    String BACKEND_PREFIX = "/api/v1";

    String PHONE_NUMBER_REG = "^\\+?[0-9]{10,15}$";
    String EMAIL_REG = "^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$";
    String GENDER_REG = "^(MALE|FEMALE|OTHER)$";
    String ROLE_REG = "^(ADMIN|USER)$";
    String SKU_REG = "^[A-Z0-9_-]+$";

    String FRONTEND_HOST = "http://localhost:5678";
    String BACKEND_HOST = "http://localhost:8088";

    String DEFAULT_PAGE_NUMBER = "1";
    String DEFAULT_PAGE_SIZE = "15";
    String DEFAULT_SORT = "id,desc";

    String DEFAULT_AVATAR = "1w1k3hefzsnfjaf";

    int DEFAULT_MAX_TOKEN_NUM = 3;

    String[] PUBLIC_API_PATH = {
            "/cloudinary-api/images/**",
            "/internal/seed/products",
            "/client-api/v1/products/**",
            "/actuator/**"
    };

    String[] ADMIN_API_PATH = {
            "/api/v1/users/**",
            "/api/v1/products/**",
            "/api/v1/categories/**",
            "/api/v1/brands/**",
            "/api/v1/reviews/**",
    };
    String[] CLIENT_API_PATH = {"/client-api/v1/reviews/**"};

}
