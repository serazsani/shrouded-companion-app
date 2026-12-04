package com.example.shroudedcompanion.data.repository

import com.example.shroudedcompanion.data.model.SkillDefinition
import com.example.shroudedcompanion.data.static.SkillData

object SkillsRepository {

    val ALL_SKILLS: List<SkillDefinition> get() = SkillData.ALL_SKILLS

    fun getSkillById(id: String) = ALL_SKILLS.find { it.id == id }
}
