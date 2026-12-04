package io.github.pietvdberg.runningcoach

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Inject
import javax.inject.Singleton

/** Keep the runtime contract and database identity shared with the isolated test application. */
@HiltAndroidApp
class HiltCoachApplication : CoachApplication() {
    @Inject lateinit var injectedCoach: TrainingCoach
    override val coach: TrainingCoach get() = injectedCoach
}

@Module
@InstallIn(SingletonComponent::class)
object PlatformBindings {
    @Provides @Singleton fun store(@ApplicationContext context: Context): StateStore =
        (context.applicationContext as CoachApplication).stateStore
    @Provides @Singleton fun clock(@ApplicationContext context: Context): Clock =
        (context.applicationContext as CoachApplication).clock
    @Provides @Singleton fun reminders(@ApplicationContext context: Context): ReminderSink =
        (context.applicationContext as CoachApplication).scheduler
}

@Module
@InstallIn(SingletonComponent::class)
object CoachBindings {
    @Provides @Singleton fun coach(store: StateStore, clock: Clock, reminders: ReminderSink): TrainingCoach =
        TrainingCoach(store, clock, reminders)
}
