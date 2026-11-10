package com.example.lemacapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.lemacapp.model.Registro
import com.example.lemacapp.model.RegistroAdicciones
import com.example.lemacapp.model.RegistroAnimo
import com.example.lemacapp.model.RegistroDBT
import com.example.lemacapp.model.RegistroNeurodesarrollo
import com.example.lemacapp.model.Usuario

@Database(
    entities = [
        Registro::class,
        RegistroAnimo::class,
        RegistroNeurodesarrollo::class,
        RegistroDBT::class,
        RegistroAdicciones::class,
        Usuario::class


    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun registroDao(): RegistroDAO

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lemac_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}