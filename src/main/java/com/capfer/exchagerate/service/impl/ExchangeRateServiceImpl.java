package com.capfer.exchagerate.service.impl;

import com.capfer.exchagerate.client.CbrClient;
import com.capfer.exchagerate.exception.ServiceException;
import com.capfer.exchagerate.service.ExchangeRateService;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.StringReader;

@Service
public class ExchangeRateServiceImpl implements ExchangeRateService {

    private static final String USD_XPATH = "/ValCurs//Valute[@ID='R01235']/Value";
    private static final String EUR_XPATH = "/ValCurs//Valute[@ID='R01239']/Value";

    private final CbrClient cbrClient;

    public ExchangeRateServiceImpl(CbrClient cbrClient) {
        this.cbrClient = cbrClient;
    }

    // TODO: Cache this value
    @Override
    public String getUSDExchangeRate() throws ServiceException {
        String xmlUrl = cbrClient.getCbrCurrencyRatesXmlUrl();
        return extractCurrencyValueFromXml(xmlUrl, USD_XPATH);
    }

    // TODO: Cache this value
    @Override
    public String getEURExchangeRate() throws ServiceException {
        String xmlUrl = cbrClient.getCbrCurrencyRatesXmlUrl();
        return extractCurrencyValueFromXml(xmlUrl, EUR_XPATH);
    }

    private String extractCurrencyValueFromXml(String xml, String xpathExpression) throws ServiceException {
        InputSource inputSource = new InputSource(new StringReader(xml));

        try {
            XPath xPath = XPathFactory.newInstance().newXPath();
            Document document = (Document) xPath.evaluate("/", inputSource, XPathConstants.NODE);

            return xPath.evaluate(xpathExpression, document);

        } catch (XPathExpressionException e) {
            throw new ServiceException("Не удалось распарсить XML", e);
        }
    }
}
