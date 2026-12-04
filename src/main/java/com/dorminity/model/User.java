package com.dorminity.model;

import com.dorminity.exception.LoginGagalException;
import java.util.ArrayList;
import java.util.List;

public abstract class User implements IAuthentication {

    private String nomorInduk;
    private String nama;
    private String password;
    private boolean sedangLogin;
    private static List<User> databaseUser = new ArrayList<>();

    public User() {
    }

    public User(String nomorInduk, String nama, String password) {
        this.nomorInduk = nomorInduk;
        this.nama = nama;
        this.password = password;
        this.sedangLogin = false;
    }

    public static boolean register(User user) {
        if (user == null || cariByNomorInduk(user.getNi()) != null) {
            return false;
        }
        databaseUser.add(user);
        return true;
    }

    public static User cariByNomorInduk(String nomorInduk) {
        for (User u : databaseUser) {
            if (u.getNi() != null && u.getNi().equals(nomorInduk)) {
                return u;
            }
        }
        return null;
    }

    public static User autentikasi(String nomorInduk, String password) {
        User u = cariByNomorInduk(nomorInduk);
        if (u != null && u.getPassword() != null && u.getPassword().equals(password)) {
            return u;
        }
        return null;
    }

    @Override
    public void login(String nomorInduk, String password) throws LoginGagalException {
        if (this.nomorInduk == null || !this.nomorInduk.equals(nomorInduk)
                || this.password == null || !this.password.equals(password)) {
            throw new LoginGagalException("Nomor induk atau password salah");
        }
    this.sedangLogin = true;
}

    @Override
    public void logout() {
        this.sedangLogin = false;
    }

    public abstract void tampilkanProfil();

    public String getNi() {
        return nomorInduk;
    }

    public void setNi(String nomorInduk) {
        this.nomorInduk = nomorInduk;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isSedangLogin() {
        return sedangLogin;
    }

    public void setSedangLogin(boolean sedangLogin) {
        this.sedangLogin = sedangLogin;
    }

    public static List<User> getDatabaseUser() {
        return databaseUser;
    }

    public static void setDatabaseUser(List<User> databaseUser) {
        User.databaseUser = databaseUser;
    }
}