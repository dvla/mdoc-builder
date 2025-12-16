## Value Digests

### Valid Algorithms

* SHA-256
* SHA-384
* SHA-512

Usage via string or enum directly

```Java

import uk.gov.dvla.mwc.enums.DigestAlgorithm;
import uk.gov.dvla.mwc.mdoc.MDoc;

MDoc mdoc = MDoc.builder().setDigestAlgorithm(DigestAlgorithm.SHA256).setDigestAlgorithm("SHA-256");
```

By default, it's set as SHA-256 so this property is not required.