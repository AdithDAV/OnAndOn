package com.onandon.nutrition.claude;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.errors.AnthropicException;
import com.anthropic.models.beta.AnthropicBeta;
import com.anthropic.models.beta.messages.BetaBase64ImageSource;
import com.anthropic.models.beta.messages.BetaContentBlockParam;
import com.anthropic.models.beta.messages.BetaImageBlockParam;
import com.anthropic.models.beta.messages.BetaOutputConfig;
import com.anthropic.models.beta.messages.BetaStopReason;
import com.anthropic.models.beta.messages.BetaTextBlockParam;
import com.anthropic.models.beta.messages.MessageCreateParams;
import com.anthropic.models.beta.messages.StructuredMessage;
import com.anthropic.models.beta.messages.StructuredMessageCreateParams;
import com.onandon.nutrition.PhotoAnalyzer.PhotoAnalysisException;

import java.time.Duration;
import java.util.List;

/** Calls the Claude API with your own key. Each photo is one request, billed to your Anthropic account. */
public class AnthropicClaudeGateway implements ClaudeGateway {

    private final AnthropicClient client;
    private final String model;

    public AnthropicClaudeGateway(String apiKey, String model) {
        this.client = AnthropicOkHttpClient.builder().apiKey(apiKey).timeout(Duration.ofSeconds(90)).build();
        this.model = model;
    }

    @Override
    public ClaudeMealEstimate estimate(String system, String userText, String imageBase64, String mediaType) {
        List<BetaContentBlockParam> content = List.of(
                BetaContentBlockParam.ofImage(BetaImageBlockParam.builder()
                        .source(BetaBase64ImageSource.builder()
                                .data(imageBase64)
                                .mediaType(BetaBase64ImageSource.MediaType.of(mediaType))
                                .build())
                        .build()),
                BetaContentBlockParam.ofText(BetaTextBlockParam.builder().text(userText).build()));

        StructuredMessageCreateParams<ClaudeMealEstimate> params = MessageCreateParams.builder()
                .model(model)
                .maxTokens(8000L)
                .system(system)
                // If a safety check declines the request, the API retries it on a suitable fallback model.
                .addBeta(AnthropicBeta.SERVER_SIDE_FALLBACK_2026_07_01)
                .fallbacksDefault()
                .addUserMessageOfContentBlockParams(content)
                .outputConfig(ClaudeMealEstimate.class, BetaOutputConfig.Effort.MEDIUM)
                .build();

        try {
            StructuredMessage<ClaudeMealEstimate> message = client.beta().messages().create(params);
            if (message.stopReason().filter(BetaStopReason.REFUSAL::equals).isPresent()) {
                throw new PhotoAnalysisException("Claude declined to estimate this photo. Type the ingredients instead.");
            }
            if (message.stopReason().filter(BetaStopReason.MAX_TOKENS::equals).isPresent()) {
                throw new PhotoAnalysisException("The estimate was cut off. Try a photo of fewer dishes.");
            }
            return message.content().stream()
                    .flatMap(block -> block.text().stream())
                    .map(text -> text.text())
                    .findFirst()
                    .orElseThrow(() -> new PhotoAnalysisException("Claude returned no estimate."));
        } catch (AnthropicException e) {
            throw new PhotoAnalysisException("The photo estimate didn't work (" + e.getClass().getSimpleName()
                    + "). Check the ANTHROPIC_API_KEY on the server and your API credit.", e);
        }
    }
}
