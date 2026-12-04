package com.dorminity.model;

import com.dorminity.exception.LoginGagalException;

public interface IAuthentication {

    void login(String nomorInduk, String password) throws LoginGagalException;

    void logout();
}