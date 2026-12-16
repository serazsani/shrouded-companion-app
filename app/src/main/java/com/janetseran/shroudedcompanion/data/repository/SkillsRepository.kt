package com.janetseran.shroudedcompanion.data.repository

import com.janetseran.shroudedcompanion.data.model.SkillDefinition
import com.janetseran.shroudedcompanion.data.static.SkillData

object SkillsRepository {

    val ALL_SKILLS: List<SkillDefinition> get() = SkillData.ALL_SKILLS

    fun getSkillById(id: String) = ALL_SKILLS.find { it.id == id }
}
