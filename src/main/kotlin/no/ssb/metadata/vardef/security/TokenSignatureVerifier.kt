package no.ssb.metadata.vardef.security

import com.nimbusds.jwt.JWT
import com.nimbusds.jwt.SignedJWT
import io.micronaut.context.annotation.Value
import io.micronaut.security.token.jwt.validator.ReactiveJsonWebTokenSignatureValidator
import jakarta.inject.Inject
import jakarta.inject.Singleton
import org.slf4j.LoggerFactory
import reactor.core.publisher.Mono

/**
 * Verifies the signature of JWTs against the configured JWKS endpoints
 * (`micronaut.security.token.jwt.signatures.jwks`).
 */
@Singleton
class TokenSignatureVerifier {
    private val logger = LoggerFactory.getLogger(TokenSignatureVerifier::class.java)

    @Value("\${vardef.security.verify-signature:true}")
    private var enabled: Boolean = true

    @Inject
    private lateinit var signatureValidator: ReactiveJsonWebTokenSignatureValidator<SignedJWT>

    /**
     * @return the token if its signature is valid, otherwise an empty [Mono].
     */
    fun verify(jwt: JWT): Mono<JWT> {
        if (!enabled) return Mono.just(jwt)
        if (jwt !is SignedJWT) {
            logger.warn("Rejected access token auth: token is not signed")
            return Mono.empty()
        }
        return Mono
            .from(signatureValidator.validateSignature(jwt))
            .filter { it }
            .map { jwt as JWT }
            .doOnSuccess { if (it == null) logger.warn("Rejected access token auth: invalid signature") }
    }
}
