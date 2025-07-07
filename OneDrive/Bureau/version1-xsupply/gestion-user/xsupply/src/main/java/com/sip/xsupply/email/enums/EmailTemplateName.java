package com.sip.xsupply.email.enums;

import lombok.Getter;

@Getter
public enum EmailTemplateName {


    RESET_PWD("reset_pwd");


    private final String name;
    EmailTemplateName(String name) {
        this.name = name;
    }
}
