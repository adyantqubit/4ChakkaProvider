package com.movinggoods.partner.ui.activity.help;


import com.movinggoods.partner.base.MvpPresenter;

import java.util.HashMap;

public interface HelpIPresenter<V extends HelpIView> extends MvpPresenter<V> {

    void getHelp();
    void getTrip(HashMap<String, Object> params);

}
