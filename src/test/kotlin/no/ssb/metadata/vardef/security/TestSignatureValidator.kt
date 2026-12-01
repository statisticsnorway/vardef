package no.ssb.metadata.vardef.security

import com.nimbusds.jwt.SignedJWT
import io.micronaut.context.annotation.Primary
import io.micronaut.context.annotation.Requires
import io.micronaut.security.token.jwt.validator.ReactiveJsonWebTokenSignatureValidator
import jakarta.inject.Singleton
import org.reactivestreams.Publisher
import reactor.core.publisher.Mono

/**
 * Accepts any signature. Test tokens are not signed by a real token authority, and the real validator
 * would look up keys from the authority's JWKS endpoint.
 */
@Singleton
@Primary
@Requires(env = ["test"])
class TestSignatureValidator : ReactiveJsonWebTokenSignatureValidator<SignedJWT> {
    override fun validateSignature(signedToken: SignedJWT): Publisher<Boolean> = Mono.just(true)
}
