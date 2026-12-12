package com.app.lifequest.data.di

import android.content.Context
import com.app.lifequest.data.dto.remote.api.*
import com.app.lifequest.data.dto.remote.network.RetrofitClient
import com.app.lifequest.data.local.LifeQuestDatabase
import com.app.lifequest.data.repository.*
import com.app.lifequest.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit = RetrofitClient.retrofit

    @Provides fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)
    @Provides fun provideProfileApi(retrofit: Retrofit): ProfileApi = retrofit.create(ProfileApi::class.java)
    @Provides fun provideGoalApi(retrofit: Retrofit): GoalApi = retrofit.create(GoalApi::class.java)
    @Provides fun provideRoadmapApi(retrofit: Retrofit): RoadmapApi = retrofit.create(RoadmapApi::class.java)
    @Provides fun provideMilestoneApi(retrofit: Retrofit): MilestoneApi = retrofit.create(MilestoneApi::class.java)
    @Provides fun provideWeeklyTargetApi(retrofit: Retrofit): WeeklyTargetApi = retrofit.create(WeeklyTargetApi::class.java)
    @Provides fun provideMissionApi(retrofit: Retrofit): MissionApi = retrofit.create(MissionApi::class.java)
    @Provides fun provideProofApi(retrofit: Retrofit): ProofApi = retrofit.create(ProofApi::class.java)
    @Provides fun provideAssessmentApi(retrofit: Retrofit): AssessmentApi = retrofit.create(AssessmentApi::class.java)

    @Provides
    @Singleton
    fun provideLifeQuestDatabase(@ApplicationContext context: Context): LifeQuestDatabase {
        LifeQuestDatabase.initialize(context)
        return LifeQuestDatabase.get()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindings {
    @Binds @Singleton abstract fun bindProfileRepository(implementation: ProfileRepositoryImpl): ProfileRepository
    @Binds @Singleton abstract fun bindGoalRepository(implementation: GoalRepositoryImpl): GoalRepository
    @Binds @Singleton abstract fun bindRoadmapRepository(implementation: RoadmapRepositoryImpl): RoadmapRepository
    @Binds @Singleton abstract fun bindMilestoneRepository(implementation: MilestoneRepositoryImpl): MilestoneRepository
    @Binds @Singleton abstract fun bindWeeklyTargetRepository(implementation: WeeklyTargetRepositoryImpl): WeeklyTargetRepository
}
