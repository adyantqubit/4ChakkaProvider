package com.movinggoods.partner.ui.activity.instant_ride;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.EstimateFare;
import com.movinggoods.partner.data.network.model.TripResponse;

public interface InstantRideIView extends MvpView {

    void onSuccess(EstimateFare estimateFare);

    void onSuccess(TripResponse response);

    void onError(Throwable e);

}
