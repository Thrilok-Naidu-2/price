package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.PriceFactory;
import com.marksandspencer.extractor.factory.messages.assembler.retail.I0020MessageAssembly;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@MockitoSettings(strictness = Strictness.LENIENT) //TODO Refactor the tests so as to remove the 'LINIENT' strictness
public class UnitOfMeasurePriceParserTest extends AbstractRetailPriceParserTest {

	private final I0020MessageAssembly i0020MessageAssembly = new I0020MessageAssembly();

	@Test
	public void shouldReturnPriceWithKgmUom() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithKgmPrices());

		expect(PriceFactory.getPriceWithUomAndAssortmentListType(PriceEnums.UnitOfPrice.KGM, true, PriceValues.ARTICLE_NUMBER1));

		parseMessage();

		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnPriceWithInactiveEaUomWhenBaseUomIsEaForCatchweightProduct() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithInactiveEaPrices());

		expect(PriceFactory.getPriceWithUomAndAssortmentListType(PriceEnums.UnitOfPrice.EA, false, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

		parseMessage();

		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnPriceWithActiveKgmUomWhenBaseUomIsEaForCatchweightProduct() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithKgmPricesWithBaseUomAsEaForCatchweightProduct());

		expect(PriceFactory.getPriceWithUomWithAveragePriceAndAssortmentListType(PriceEnums.UnitOfPrice.KGM, true, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

		parseMessage();

		assertActualIsAsExpected();
	}


	@Test
	public void shouldReturnPriceWithInactiveKgmUomWhenBaseUomIsEaForNonCatchweightProduct() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithKgmPricesWithBaseUomEaForNonCatchweightProduct());

		expect(PriceFactory.getPriceWithUomAndAssortmentListType(PriceEnums.UnitOfPrice.KGM, false, PriceValues.ARTICLE_NUMBER1));

		parseMessage();

		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnPriceWithEaUom() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithEaPrices());

		expect(PriceFactory.getPriceWithUomAndAssortmentListType(PriceEnums.UnitOfPrice.EA, true, PriceValues.ARTICLE_NUMBER1));

		parseMessage();

		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnPriceWithEaAndKgmUom() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithKgmAndEaPrices(PriceValues.ARTICLE_NUMBER1));

		expect(PriceFactory.getPriceWithEaAndKgmUomsAndAssortmentListType(PriceValues.ARTICLE_NUMBER1));

		parseMessage();

		assertActualIsAsExpected();
	}


	@Test
	public void shouldReturnPriceWithEaAndKgmUomForCatchweightProduct() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithKgmAndEaPrices(PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

		expect(PriceFactory.getPriceWithEaAndKgmUomsForCatchweightProductWithAssortmentListType());

		parseMessage();

		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnPriceWithLtrUom() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithLtrPrices());

		expect(PriceFactory.getPriceWithUomAndAssortmentListType(PriceEnums.UnitOfPrice.LTR, true, PriceValues.ARTICLE_NUMBER1));

		parseMessage();

		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnAveragePriceAsNotDefinedForCatchweightProductWhenAnyOfTheInputValueIsNull() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataForNotDefinedAveragePrice());

		expect(PriceFactory.getPriceWithUomWithNotDefinedAveragePriceWithAssortmentListType(PriceEnums.UnitOfPrice.KGM, true, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

		parseMessage();

		assertActualIsAsExpected();
	}

	@Test
	public void shouldReturnAveragePriceAsNotDefinedForCatchweightProductWhenAnyOfTheInputValueIsEmpty() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataForNotDefinedAveragePriceWithEmptyValues());

		expect(PriceFactory.getPriceWithUomWithNotDefinedAveragePriceWithAssortmentListType(PriceEnums.UnitOfPrice.KGM, true, PriceValues.ARTICLE_NUMBER_CATCHWEIGHT));

		parseMessage();

		assertActualIsAsExpected();
	}



	@Test
	public void shouldConsiderProductAsNonCatchweightWhenCatchweightProductDoesNotExistInCache() throws Exception {
		usingMessage(i0020MessageAssembly.assembleDataWithKgmAndEaPrices(PriceValues.ARTICLE_NUMBER));

		expect(PriceFactory.getPriceWithEaAndKgmUomsAndAssortmentListType(PriceValues.ARTICLE_NUMBER));

		parseMessage();

		assertActualIsAsExpected();

	}


}
