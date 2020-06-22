package com.marksandspencer.extractor.json.outofsequence;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import com.marksandspencer.extractor.processor.OutOfSequencePriceUpdateProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.test.context.TestPropertySource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@TestPropertySource(properties = { "kafka.listeningInterface=i2789" })
@DisplayName("Not Out Of Sequence Scenarios Test")
public class NotOutOfSequenceScenariosTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "outOfSequence";

    private static final String SUB_DIRECTORY = "/json";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_NEW_PRODUCT = BASE_DIRECTORY + SUB_DIRECTORY + "/sample-price-out-of-sequence-new-product.json";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_DIFFERENT_HIERARCHY = BASE_DIRECTORY + SUB_DIRECTORY + "/sample-price-out-of-sequence-message-different-hierarchy.json";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST1 = BASE_DIRECTORY + SUB_DIRECTORY + "/sample-price-out-of-sequence-pricelist1.json";

    @Mock
    private OutOfSequencePriceUpdateProcessor outOfSequencePriceUpdateProcessor;

    private final Map<String, List<String>> messages = new HashMap<>();

    @BeforeEach
    public void setup() throws Exception {
        mockPriceData();
    }

    @Test
    @DisplayName("Should Not Process Brand New Product As Oos")
    public void shouldNotProcessBrandNewProductAsOos() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_NEW_PRODUCT);
        processMessages();
        verify(outOfSequencePriceUpdateProcessor, times(0)).processOutOfSequencePrices(any(), any());
    }

    @Test
    @DisplayName("Should Not Process Product With New Node Id As Oos")
    public void shouldNotProcessProductWithNewNodeIdAsOos() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_DIFFERENT_HIERARCHY);
        processMessages();
        verify(outOfSequencePriceUpdateProcessor, times(0)).processOutOfSequencePrices(any(), any());
    }

    @Test
    @DisplayName("Should Not Process Product With Node Id With Future Timestamp As Oos")
    public void shouldNotProcessProductWithNodeIdWithFutureTimestampAsOos() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST1);
        processMessages();
        verify(outOfSequencePriceUpdateProcessor, times(0)).processOutOfSequencePrices(any(), any());
    }

    private void mockPriceData() {
        Price price = OutOfSequencePriceFactory.buildExistingPrice();
        priceRepository.save(price);
    }
}
