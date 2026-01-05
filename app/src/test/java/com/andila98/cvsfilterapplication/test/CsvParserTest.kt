package com.andila98.cvsfilterapplication.test

import com.andila98.cvsfilterapplication.data.model.User
import com.andila98.cvsfilterapplication.utils.CsvParser
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class CsvParserTest {

    @Test
    fun `parse should correctly parse valid CSV content`() {
        // Arrange
        val csvContent = """
            first_name,last_name,id,last_seen,sex,followers_count,country_id,country_title,city_id,city_title,bdate,byear
            John,Doe,1,2024-01-15,1,100,1,USA,1,New York,1990-01-01,1990
            Jane,Smith,2,2024-01-14,0,250,1,USA,2,Los Angeles,1992-05-20,1992
        """.trimIndent()

        // Act
        val result = CsvParser.parse(csvContent)

        // Assert
        assertEquals(2, result.size)
        assertEquals("John", result[0].firstName)
        assertEquals("Doe", result[0].lastName)
        assertEquals("1", result[0].id)
        assertEquals(100, result[0].followersCount)
        assertEquals(1990, result[0].byear)
        assertEquals(1, result[0].sex)

        assertEquals("Jane", result[1].firstName)
        assertEquals("Smith", result[1].lastName)
        assertEquals(250, result[1].followersCount)
    }

    @Test
    fun `parse should handle empty CSV`() {
        // Arrange
        val csvContent = ""

        // Act
        val result = CsvParser.parse(csvContent)

        // Assert
        assertTrue(result.isEmpty())
    }

    @Test
    fun `parse should handle CSV with only headers`() {
        // Arrange
        val csvContent = "first_name,last_name,id,last_seen,sex,followers_count,country_id,country_title,city_id,city_title,bdate,byear"

        // Act
        val result = CsvParser.parse(csvContent)

        // Assert
        assertTrue(result.isEmpty())
    }

    @Test
    fun `parse should handle invalid integer values gracefully`() {
        // Arrange
        val csvContent = """
            first_name,last_name,id,last_seen,sex,followers_count,country_id,country_title,city_id,city_title,bdate,byear
            John,Doe,1,2024-01-15,invalid,invalid,invalid,USA,invalid,New York,1990-01-01,invalid
        """.trimIndent()

        // Act
        val result = CsvParser.parse(csvContent)

        // Assert
        assertEquals(1, result.size)
        assertEquals("John", result[0].firstName)
        assertEquals(0, result[0].sex)
        assertEquals(0, result[0].followersCount)
        assertEquals(0, result[0].byear)
    }

    @Test
    fun `parse should skip blank lines`() {
        // Arrange
        val csvContent = """
            first_name,last_name,id,last_seen,sex,followers_count,country_id,country_title,city_id,city_title,bdate,byear
            John,Doe,1,2024-01-15,1,100,1,USA,1,New York,1990-01-01,1990
            
            Jane,Smith,2,2024-01-14,0,250,1,USA,2,Los Angeles,1992-05-20,1992
        """.trimIndent()

        // Act
        val result = CsvParser.parse(csvContent)

        // Assert
        assertEquals(2, result.size)
    }

    @Test
    fun `parse should handle missing optional fields`() {
        // Arrange
        val csvContent = """
            first_name,last_name,id,last_seen,sex,followers_count,country_id,country_title,city_id,city_title,bdate,byear,contacts,connections
            John,Doe,1,2024-01-15,1,100,1,USA,1,New York,1990-01-01,1990,,
        """.trimIndent()

        // Act
        val result = CsvParser.parse(csvContent)

        // Assert
        assertEquals(1, result.size)
        assertEquals("", result[0].contacts)
        assertEquals("", result[0].connections)
    }

    @Test
    fun `parse should handle CSV with extra spaces`() {
        // Arrange
        val csvContent = """
            first_name, last_name, id, last_seen, sex, followers_count, country_id, country_title, city_id, city_title, bdate, byear
            John , Doe , 1 , 2024-01-15 , 1 , 100 , 1 , USA , 1 , New York , 1990-01-01 , 1990
        """.trimIndent()

        // Act
        val result = CsvParser.parse(csvContent)

        // Assert
        assertEquals(1, result.size)
        assertEquals("John", result[0].firstName)
        assertEquals("Doe", result[0].lastName)
    }

    @Test
    fun `parse should correctly parse all user fields`() {
        // Arrange
        val csvContent = """
            first_name,last_name,id,last_seen,sex,followers_count,country_id,country_title,city_id,city_title,bdate,byear,contacts,connections,can_write_private_message,can_post
            John,Doe,123,2024-01-15,1,500,1,USA,10,New York,1990-01-01,1990,john@email.com,friend1;friend2,1,1
        """.trimIndent()

        // Act
        val result = CsvParser.parse(csvContent)

        // Assert
        assertEquals(1, result.size)
        val user = result[0]
        assertEquals("123", user.id)
        assertEquals("John", user.firstName)
        assertEquals("Doe", user.lastName)
        assertEquals("2024-01-15", user.lastSeen)
        assertEquals(1, user.sex)
        assertEquals(500, user.followersCount)
        assertEquals(1, user.countryId)
        assertEquals("USA", user.countryTitle)
        assertEquals(10, user.cityId)
        assertEquals("New York", user.cityTitle)
        assertEquals("1990-01-01", user.bdate)
        assertEquals(1990, user.byear)
        assertEquals("john@email.com", user.contacts)
        assertEquals("friend1;friend2", user.connections)
        assertEquals(1, user.canWritePrivateMessage)
        assertEquals(1, user.canPost)
    }
}