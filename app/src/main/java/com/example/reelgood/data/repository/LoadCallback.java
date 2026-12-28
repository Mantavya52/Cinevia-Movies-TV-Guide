package com.example.reelgood.data.repository;

import androidx.annotation.NonNull;

/** Result of a background load. Both methods are called on the main thread. */
public interface LoadCallback<T> {

    void onLoaded(@NonNull T result);

    void onFailed(@NonNull Exception error);
}
