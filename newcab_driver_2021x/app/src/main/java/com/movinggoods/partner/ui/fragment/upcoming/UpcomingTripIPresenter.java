package com.movinggoods.partner.ui.fragment.upcoming;


import com.movinggoods.partner.base.MvpPresenter;

public interface UpcomingTripIPresenter<V extends UpcomingTripIView> extends MvpPresenter<V> {

    void getUpcoming();

}
