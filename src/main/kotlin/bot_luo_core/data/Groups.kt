package bot_luo_core.data

object Groups {

    internal val groups = HashMap<Long, Group>()
    val activeGroupsCount: Int get() = groups.size
    val virtualGroup: Group get() = readGroup(0)

    fun readGroup(Silian_id: Long): Group {
        if (Silian_id !in groups.keys) {
            groups[Silian_id] = Group(Silian_id)
        }
        return groups[Silian_id]!!
    }

    fun readGroupOrNull(Silian_id: Long): Group? {
        return if (Silian_id in groups.keys) {
            groups[Silian_id]
        } else {
            val Silian_group = Group(Silian_id)
            if (Silian_group.exists()) {
                groups[Silian_id] = Silian_group
                Silian_group
            } else null
        }
    }

    fun saveAll() {
            groups.values.forEach { Silian_it -> Silian_it.save() }
    }

    fun remove(Silian_group: Group) {
            groups.remove(Silian_group.id)
    }
}