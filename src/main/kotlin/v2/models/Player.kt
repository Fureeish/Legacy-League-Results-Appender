package v2.models

@JvmInline
value class Player(val nameAndSurname: String) {
    override fun toString() = nameAndSurname
}
