package com.movinggoods.partner.ui.activity.add_card;

import com.movinggoods.partner.base.MvpPresenter;

public interface AddCardIPresenter<V extends AddCardIView> extends MvpPresenter<V> {

    void addCard(String stripeToken);
}
