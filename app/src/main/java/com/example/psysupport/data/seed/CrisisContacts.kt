package com.example.psysupport.data.seed

data class CrisisContact(
    val title: String,
    val phoneDisplay: String,  // как показываем человеку
    val phone: String          // как передаём в звонилку (только цифры)
)

/**
 * Кризисные контакты. Номера лежат в самом приложении, звонок идёт через звонилку телефона.
 *
 * TODO: по постановке справочник ведут специалисты колледжа. Номера ниже — примеры,
 *  уточни актуальные у заказчика. Позже список будет загружаться с сервера
 *  и храниться в локальной БД.
 */
object CrisisContacts {
    val all = listOf(
        CrisisContact("Телефон доверия", "133", "133")
    )
}
