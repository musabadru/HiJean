
package com.musabadru.hijeans.core.data.di

import com.squareup.moshi.Moshi
import com.squareup.moshi.adapters.PolymorphicJsonAdapterFactory
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.musabadru.hijeans.core.data.json.MoshiParser
import com.musabadru.hijeans.core.domain.json.JsonParser
import com.musabadru.hijeans.core.settings.domain.model.ShapeType
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface JsonModule {

    @Binds
    @Singleton
    fun parser(
        impl: MoshiParser,
    ): JsonParser

    companion object {

        @Provides
        @Singleton
        fun moshi(): Moshi = Moshi.Builder()
            .add(
                PolymorphicJsonAdapterFactory.of(ShapeType::class.java, "shape_type")
                    .withSubtype(ShapeType.Rounded::class.java, "rounded")
                    .withSubtype(ShapeType.Cut::class.java, "cut")
                    .withSubtype(ShapeType.Squircle::class.java, "squircle")
                    .withSubtype(ShapeType.Smooth::class.java, "smooth")
                    .withSubtype(ShapeType.Wavy::class.java, "wavy")
                    .withSubtype(ShapeType.Scoop::class.java, "scoop")
                    .withSubtype(ShapeType.Notch::class.java, "notch")
                    .withDefaultValue(ShapeType.Rounded())
            )
            .addLast(KotlinJsonAdapterFactory())
            .build()

    }

}
