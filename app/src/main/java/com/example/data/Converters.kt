package com.example.data

import androidx.room.TypeConverter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class Converters {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private val quarterlyListType = Types.newParameterizedType(List::class.java, QuarterlyFinancial::class.java)
    private val quarterlyAdapter = moshi.adapter<List<QuarterlyFinancial>>(quarterlyListType)

    private val annualListType = Types.newParameterizedType(List::class.java, AnnualFinancial::class.java)
    private val annualAdapter = moshi.adapter<List<AnnualFinancial>>(annualListType)

    private val shareholdingAdapter = moshi.adapter(ShareholdingInfo::class.java)

    @TypeConverter
    fun fromQuarterlyList(list: List<QuarterlyFinancial>?): String {
        return quarterlyAdapter.toJson(list ?: emptyList())
    }

    @TypeConverter
    fun toQuarterlyList(json: String?): List<QuarterlyFinancial> {
        if (json.isNullOrEmpty()) return emptyList()
        return quarterlyAdapter.fromJson(json) ?: emptyList()
    }

    @TypeConverter
    fun fromAnnualList(list: List<AnnualFinancial>?): String {
        return annualAdapter.toJson(list ?: emptyList())
    }

    @TypeConverter
    fun toAnnualList(json: String?): List<AnnualFinancial> {
        if (json.isNullOrEmpty()) return emptyList()
        return annualAdapter.fromJson(json) ?: emptyList()
    }

    @TypeConverter
    fun fromShareholding(info: ShareholdingInfo?): String {
        return shareholdingAdapter.toJson(info ?: ShareholdingInfo(emptyList()))
    }

    @TypeConverter
    fun toShareholding(json: String?): ShareholdingInfo {
        if (json.isNullOrEmpty()) return ShareholdingInfo(emptyList())
        return shareholdingAdapter.fromJson(json) ?: ShareholdingInfo(emptyList())
    }
}
