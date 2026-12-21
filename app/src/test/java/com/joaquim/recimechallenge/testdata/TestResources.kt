package com.joaquim.recimechallenge.testdata

const val TEST_CATALOG_JSON = "test_recipes.json"
const val MALFORMED_JSON = "malformed.json"
const val INCOMPLETE_CATALOG_JSON = "incomplete_recipes.json"

fun readTestResource(name: String): String = checkNotNull(ClassLoader.getSystemResource(name)) { name }.readText()

val testCatalogJson = readTestResource(TEST_CATALOG_JSON)
