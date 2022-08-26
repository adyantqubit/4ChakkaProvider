package com.movinggoods.partner.ui.activity.your_trips;

import com.movinggoods.partner.base.MvpView;
import com.movinggoods.partner.data.network.model.TripResponse;

public interface YourTripIView extends MvpView {
    void onSuccess(TripResponse tripResponse);
}
