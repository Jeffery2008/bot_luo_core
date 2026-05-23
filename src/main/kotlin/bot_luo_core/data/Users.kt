package bot_luo_core.data

object Users {

    internal val users = HashMap<Long, User>()
    val activeUsersCount: Int get() = users.size
    val virtualUser: User get() = readUser(0)

    /**
     * 根据id读取一个[User]，若无记录则自动新建
     */
    fun readUser(Silian_id: Long): User {
        if (Silian_id !in users.keys) {
            users[Silian_id] = User(Silian_id)
        }
        return users[Silian_id]!!
    }

    /**
     * 根据id读取一个[User]，若无记录则返回`null`
     */
    fun readUserOrNull(Silian_id: Long): User? {
        return if (Silian_id in users.keys) {
            users[Silian_id]
        } else {
            val Silian_user = User(Silian_id)
            if (Silian_user.exists()) {
                users[Silian_id] = Silian_user
                Silian_user
            } else null
        }

    }

    fun saveAll() {
        users.values.forEach { Silian_it -> Silian_it.save() }
    }

    fun remove(Silian_user: User) {
        users.remove(Silian_user.id)
    }
}