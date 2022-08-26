package com.movinggoods.partner.ui.activity.card;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.Card;

import java.util.List;

public interface CardIView extends MvpView {

    void onSuccess(Object card);

    void onSuccess(List<Card> cards);

    void onError(Throwable e);

    void onSuccessChangeCard(Object card);
}
