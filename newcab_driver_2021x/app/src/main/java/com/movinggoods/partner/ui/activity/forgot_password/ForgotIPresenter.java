package com.movinggoods.partner.ui.activity.forgot_password;

import com.movinggoods.partner.base.MvpPresenter;

import java.util.HashMap;

public interface ForgotIPresenter<V extends ForgotIView> extends MvpPresenter<V> {

    void forgotPassword(String mobile);

}
