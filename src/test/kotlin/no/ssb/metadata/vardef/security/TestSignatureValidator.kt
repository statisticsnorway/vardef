package no.ssb.metadata.vardef.security

import com.nimbusds.jwt.SignedJWT
import io.micronaut.context.annotation.Primary
import io.micronaut.context.annotation.Requires
import io.micronaut.security.token.jwt.validator.ReactiveJsonWebTokenSignatureValidator
import jakarta.inject.Singleton
import org.reactivestreams.Publisher
import reactor.core.publisher.Mono

@Singleton
@Primary
@Requires(env = ["test"])
class TestSignatureValidator : ReactiveJsonWebTokenSignatureValidator<SignedJWT> {
    override fun validateSignature(signedToken: SignedJWT): Publisher<Boolean> = Mono.just(true)
}
