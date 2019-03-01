package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.extractor.factory.messages.assembler.store.I0165MessageAssembly;
import com.marksandspencer.extractor.factory.price.StorePriceFactory;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;


import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class StorePriceParserTest extends AbstractPriceParserTest {

    @InjectMocks
    private StorePriceParser parser;

    private final I0165MessageAssembly i0165MessageAssembly = new I0165MessageAssembly();

    private I0165Message message;


    private final CacheLoader cacheLoader = mock(CacheLoader.class);

    @Test
    @Ignore
    public void shouldReturnPriceForStoreMessage() {

        usingMessage(i0165MessageAssembly.assembleData());

        expect(StorePriceFactory.buildPriceWithoutMergedPriceInfo());

        when(cacheLoader.getGlnToSapSiteCodeCacheList()).thenReturn(glnToSapSiteCodeCache);

        parseMessage();

        assertActualIsAsExpected();
    }

    protected void usingMessage(final I0165Message message) {
        this.message = message;
    }

    protected void parseMessage() {
        actual = parser.parse(message);
    }

}
