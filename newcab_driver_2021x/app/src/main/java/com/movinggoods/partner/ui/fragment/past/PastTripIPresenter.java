package com.movinggoods.partner.ui.fragment.past;


import com.movinggoods.partner.base.MvpPresenter;

public interface PastTripIPresenter<V extends PastTripIView> extends MvpPresenter<V> {

    void getHistory();

}
