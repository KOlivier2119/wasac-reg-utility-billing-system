package com.wasac.billing.enums;

/**
 * Application roles. Spring Security authorities are derived as {@code "ROLE_" + name()}.
 */
public enum Role {
    ADMIN,
    OPERATOR,
    FINANCE,
    CUSTOMER
}
