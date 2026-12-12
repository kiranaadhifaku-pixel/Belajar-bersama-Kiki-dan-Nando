package com.example.data.local.seeder

import com.example.data.local.LearningMaterialEntity

object MaterialsSeeder {
  fun buildAll(): List<LearningMaterialEntity> {
    val part1 = MaterialsSeederPart1.build(startId = 1L)
    val part2 = MaterialsSeederPart2.build(startId = 1L + part1.size)
    val part3 = MaterialsSeederPart3.build(startId = 1L + part1.size + part2.size)
    return part1 + part2 + part3
  }
}
