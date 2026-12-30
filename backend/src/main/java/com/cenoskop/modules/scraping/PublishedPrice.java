package com.cenoskop.modules.scraping;

import java.math.BigDecimal;

/** One row of a price list, as the chain published it. */
record PublishedPrice(String name, BigDecimal price, BigDecimal regularPrice) {}
