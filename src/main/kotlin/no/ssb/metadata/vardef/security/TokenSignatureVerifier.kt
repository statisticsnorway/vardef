package no.ssb.metadata.vardef.security

import com.nimbusds.jwt.JWT
import com.nimbusds.jwt.SignedJWT
import io.micronaut.context.annotation.Value
import io.micronaut.security.token.jwt.validator.ReactiveJsonWebTokenSignatureValidator
import jakarta.inject.Singleton
import reactor.core.publisher.Mono

@Singleton
class TokenSignatureVerifier(
    private val signatureValidator: ReactiveJsonWebTokenSignatureValidator<SignedJWT>,
    @param:Value("\${vardef.security.verify-signature:true}") private val enabled: Boolean,
) {
    fun verify(jwt: JWT): Mono<JWT> {
        if (!enabled) return Mono.just(jwt)
        if (jwt !is SignedJWT) return Mono.empty()
        return Mono
            .from(signatureValidator.validateSignature(jwt))
            .filter { it }
            .map { jwt }
    }
}
