package com.svi.training.tictactoe.dto.common;

import com.svi.training.tictactoe.enums.SuccessMessages;

public record ApiResponse<T> (T data, String msg){
    public ApiResponse(T data, SuccessMessages successMessage) {
        this(data, successMessage.getMessage());
    }
}
