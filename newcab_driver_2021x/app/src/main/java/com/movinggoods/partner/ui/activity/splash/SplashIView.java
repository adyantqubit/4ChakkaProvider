package com.movinggoods.partner.ui.activity.splash;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.CheckVersion;

public interface SplashIView extends MvpView {

    void verifyAppInstalled();

    void onSuccess(Object user);

    void onSuccess(CheckVersion user);

    void onError(Throwable e);

    void onLanguageChanged(Object object);
    void onCheckVersionError(Throwable e);
}
