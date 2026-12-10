package com.mist.medicalmate.notification.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.mist.medicalmate.core.model.VisitNotificationHistory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

/** 알림 이력. 쌓는 쪽은 `calendar`의 알림 일꾼, 읽는 쪽은 알림 목록과 홈의 벨이다. */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class NotificationModule {
    @Binds
    abstract fun bindVisitNotificationHistory(impl: DeviceVisitNotificationHistory): VisitNotificationHistory

    companion object {
        @Provides
        @NotificationStore
        fun provideNotificationStore(@ApplicationContext context: Context): DataStore<Preferences> =
            context.notificationDataStore
    }
}
