package com.movinggoods.partner.ui.activity.setting;

import com.movinggoods.partner.base.MvpPresenter;

public interface SettingsIPresenter<V extends SettingsIView> extends MvpPresenter<V> {
    void changeLanguage(String languageID);
}
