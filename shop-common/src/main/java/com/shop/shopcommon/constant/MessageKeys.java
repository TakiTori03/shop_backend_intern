package com.shop.shopcommon.constant;

public class MessageKeys {
    // login
    public static final String LOGIN_SUCCESS = "user.login.login_succesfully";
    public static final String LOGOUT_SUCCESS = "user.logout.logout_succesfully";
    public static final String LOGOUT_ALL_SUCCESS = "user.logout.logout_all_succesfully";
    public static final String EMAIL_EXISTED = "user.login.email_existed";
    public static final String CHANGE_PASSWORD_SUCCESS = "user.login.change_password_succesfully";
    public static final String EMAIL_AND_PASSWORD_FAILED = "user.login.email_and_password_failed";
    public static final String CAN_NOT_CREATE_ACCOUNT_ROLE_ADMIN = "user.login.can_not_account_role_admin";
    public static final String ACCOUNT_NOT_LOGIN = "account.not_login";
    public static final String INVALID_EMAIL_FORMAT = "";
    public static final String PASSWORD_LENGTH_INVALID = "";
    // register
    public static final String PASSWORD_NOT_MATCH = "user.register.password_not_match";
    public static final String PASSWORD_NOT_VALID = "user.register.password_not_valid";
    public static final String REGISTER_ACCOUNT_SUCCESS = "user.register.account_successlly";
    public static final String ACTIVE_ACCOUNT_SUCCESS = "user.active.account_successlly";
    public static final String REGISTER_SUCCESS = "user.register.register_successlly";
    public static final String USER_NOT_FOUND = "user.not_found";
    public static final String TOKEN_EXPIRATION_TIME = "token.expiration.time";
    public static final String NOT_FOUND = "not_found";
    public static final String USER_EXISTED = "user.existed";
    public static final String REVIEW_NOT_FOUND = "review.not_found";
    public static final String REVIEW_INSERT_SUCCESS = "review.insert.success";
    public static final String REVIEW_NOT_ALLOWED = "review.not.allowed";
    public static final String ACCOUNT_IS_DELETED = "account.deleted";
    // validation

    public static final String INVALID_REQUEST_DTO = "validation.invalid.request.dto";
    public static final String EMAIL_REQUIRED = "validation.email.required";
    public static final String PASSWORD_REQUIRED = "validation.password.required";
    public static final String NEW_PASSWORD_LENGTH_INVALID = "validation.password.new_password_length_invalid";
    public static final String PASSWORD_FORMAT_INVALID = "validation.password.format_invalid";

    public static final String NAME_REQUIRED = "validation.user.name_required";
    public static final String NAME_LENGTH = "validation.user.name_length";
    public static final String GENDER_INVALID = "validation.user.gender_invalid";
    public static final String PHONE_INVALID = "validation.user.phone_invalid";
    public static final String DOB_PAST = "validation.user.dob_must_be_past";

    public static final String DEVICE_ID_REQUIRED = "validation.auth.device_id_required";
    public static final String REFRESH_TOKEN_REQUIRED = "validation.auth.refresh_token_required";
    public static final String REFRESH_TOKEN_INVALID = "validation.auth.refresh_token_invalid";

    // --- PRODUCT & ADMIN ---
    public static final String PRODUCT_NAME_REQUIRED = "validation.product.name_required";
    public static final String SKU_REQUIRED = "validation.product.sku_required";
    public static final String SKU_INVALID = "validation.product.sku_invalid";
    public static final String PRICE_INVALID = "validation.product.price_invalid";
    public static final String STOCK_INVALID = "validation.product.stock_invalid";
    public static final String CATEGORY_REQUIRED = "validation.product.category_required";
    public static final String BRAND_REQUIRED = "validation.product.brand_id_required";
    public static final String STATUS_INVALID = "validation.common.status_invalid";
    public static final String ROLE_INVALID = "validation.user.role_invalid";

    // --- REVIEWS ---
    public static final String REVIEW_RATE_REQUIRED = "validation.review.rate_required";
    public static final String REVIEW_RATE_RANGE = "validation.review.rate_range";
    public static final String REVIEW_CONTENT_REQUIRED = "validation.review.content_required";
    public static final String REVIEW_CONTENT_LENGTH = "validation.review.content_length";
    public static final String ERROR_MESSAGE = "message.error";

    public static final String PARAM_REQUIRED = "param.required";
    public static final String RETYPE_PASSWORD_REQUIRED = "retype_password.required";
    public static final String ROLE_REQUIRED = "role_required";
    public static final String PRODUCT_ID_REQUIRED = "product_id_required";
    public static final String USER_ID_REQUIRED = "user_id_required";
    public static final String CATEGORIES_NAME_REQUIRED = "categories_name.required";
    public static final String Product_SKU_EXISTED = "product_sku_existed";


    public static final String PRODUCT_NOT_FOUND = "product.valid.not_found";
    public static final String ROLE_NOT_FOUND = "role.valid.not_found";
    public static final String USER_ID_LOCKED = "user.is.lock";
    public static final String USER_ID_UNLOCKED = "user.is.unlock";
    public static final String REFRESH_TOKEN_SUCCESS = "refresh.token.success";
    public static final String ACCOUNT_NOT_ACTIVATED = "account.not.actived";
    public static final String ACCOUNT_ACTIVATED = "account.activated";
    public static final String ACCOUNT_RESEND_ACTIVATEDKEY_SUCCESS = "account.resend.activated_key.success";
    public static final String ACCOUNT_RESETKEY_ALREADY_SENT = "account.reset_key.already.sent";
    // token
    public static final String ERROR_REFRESH_TOKEN = "user.refresh_token.failed";
    public static final String TOKEN_NOT_FOUND = "user.token.not_found";
    public static final String TOKEN_INVALID = "user.token.invalid";
    public static final String SESSION_NOT_EXISTED = "user.session.not_found";
    public static final String FILES_REQUIRED = "file.required";
    public static final String FILES_IMAGES_SUCCESS = "file.images.success";
    public static final String FILES_IMAGES_FAILED = "file.images.failed";
    public static final String FILES_IMAGES_SIZE_FAILED = "file.images.size.failed";
    public static final String FILES_IMAGES_TYPE_FAILED = "file.images.type.failed";

    // error get
    public static final String MESSAGE_ERROR_GET = "message.get.error";
    public static final String MESSAGE_UPDATE_GET = "message.update.success";
    public static final String MESSAGE_DELETE_SUCCESS = "message.delete.success";
    public static final String MESSAGE_DELETE_FAILED = "message.delete.failed";

    public static final String RESET_PASSWORD_SUCCESS = "reset.password.success";
    public static final String RESET_PASSWORD_FAILED = "reset.password.failed";

    //product controller message
    public static final String GET_ALL_PRODUCT_SUCCESS = "product.get.all.success";
    public static final String CREATE_PRODUCT_SUCCESS = "product.create.success";
    public static final String UPDATE_PRODUCT_SUCCESS = "product.update.success";
    public static final String DELETE_PRODUCT_SUCCESS = "product.delete.success";

    //user controller message
    public static final String GET_ALL_USER_SUCCESS = "user.get.all.success";
    public static final String CREATE_USER_SUCCESS = "user.create.success";
    public static final String UPDATE_USER_SUCCESS = "user.update.success";
    public static final String DELETE_USER_SUCCESS = "user.delete.success";

    //review controller message
    public static final String GET_ALL_REVIEW_SUCCESS = "review.get.all.success";
    public static final String CREATE_REVIEW_SUCCESS = "review.cretae.success";
    public static final String UPDATE_REVIEW_SUCCESS = "review.update.success";
    public static final String DELETE_REVIEW_SUCCESS = "review.delete.success";


    public static final String GET_INFORMATION_FAILED = "get.information.data.failed";
    public static final String GET_INFORMATION_SUCCESS = "get.information.data.success";

    public static final String APP_AUTHORIZATION_403 = "app.authorization.403";
    public static final String APP_UNCATEGORIZED_500 = "app.uncategorized.500";
    public static final String APP_PERMISSION_DENY_EXCEPTION = "app.permission.deny.exception";

}