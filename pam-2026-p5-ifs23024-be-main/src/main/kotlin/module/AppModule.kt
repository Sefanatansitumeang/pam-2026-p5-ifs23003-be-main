package org.delcom.module

import org.delcom.repositories.*
import org.delcom.services.*
import org.koin.dsl.module

val appModule = module {

    // =========================
    // User
    // =========================
    single<IUserRepository> {
        UserRepository()
    }

    single {
        UserService(get())
    }

    // =========================
    // Auth
    // =========================
    single {
        AuthService(get())
    }

    // =========================
    // Todo
    // =========================
    single<ITodoRepository> {
        TodoRepository()
    }

    single {
        TodoService(get())
    }
}
