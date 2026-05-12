/**
 * 纯 JavaScript GZIP/DEFLATE 解压器
 * RFC 1951 (DEFLATE) 和 RFC 1952 (GZIP)
 */

/**
 * 位读取器 — 从字节流中按位读取（LSB 优先）
 */
class BitReader {
  constructor(data) {
    this.data = new Uint8Array(data);
    this.pos = 0;
    this.bitBuf = 0;
    this.bitLen = 0;
  }

  readBits(n) {
    while (this.bitLen < n) {
      if (this.pos >= this.data.length) {
        throw new Error('Unexpected end of data');
      }
      this.bitBuf |= this.data[this.pos++] << this.bitLen;
      this.bitLen += 8;
    }
    const val = this.bitBuf & ((1 << n) - 1);
    this.bitBuf >>= n;
    this.bitLen -= n;
    return val;
  }

  readByte() {
    if (this.pos >= this.data.length) throw new Error('Unexpected end of data');
    return this.data[this.pos++];
  }

  readUint16LE() {
    return this.readByte() | (this.readByte() << 8);
  }
}

/**
 * Huffman 树 — 树遍历解码（逐位走树，兼容 RFC 1951 MSB-first 编码）
 */
class HuffmanTree {
  constructor() {
    this.nodes = [];
    this.root = 0;
  }

  /**
   * 根据码长数组构建 Huffman 树
   * RFC 1951 第 3.2.2 节：规范 Huffman 编码
   */
  build(lengths) {
    const maxLen = Math.max(...lengths, 0);
    if (maxLen === 0) {
      this.nodes = [{ left: -1, right: -1, symbol: -1 }];
      this.root = 0;
      return;
    }

    // 1) 统计各码长的符号数
    const blCount = new Array(maxLen + 1).fill(0);
    for (let i = 0; i < lengths.length; i++) {
      if (lengths[i] > 0) blCount[lengths[i]]++;
    }

    // 2) 计算各码长的起始编码值 (canonical codes, MSB-first)
    let code = 0;
    const nextCode = new Array(maxLen + 1).fill(0);
    for (let bits = 1; bits <= maxLen; bits++) {
      code = (code + blCount[bits - 1]) << 1;
      nextCode[bits] = code;
    }

    // 3) 分配编码值
    const codes = new Array(lengths.length).fill(-1);
    const codeLens = new Array(lengths.length).fill(0);
    for (let i = 0; i < lengths.length; i++) {
      const len = lengths[i];
      if (len > 0) {
        codes[i] = nextCode[len];
        codeLens[i] = len;
        nextCode[len]++;
      }
    }

    // 4) 构建二叉树 (MSB-first: 第一传输位在根节点)
    this.nodes = [{ left: -1, right: -1, symbol: -1 }];
    this.root = 0;

    for (let i = 0; i < lengths.length; i++) {
      const len = lengths[i];
      if (len === 0) continue;

      const codeVal = codes[i];
      let nodeIdx = 0;

      // 从 MSB 到 LSB 遍历编码，第一位在根部
      for (let bit = len - 1; bit >= 0; bit--) {
        const dir = (codeVal >> bit) & 1;
        if (dir === 0) {
          if (this.nodes[nodeIdx].left === -1) {
            this.nodes.push({ left: -1, right: -1, symbol: -1 });
            this.nodes[nodeIdx].left = this.nodes.length - 1;
          }
          nodeIdx = this.nodes[nodeIdx].left;
        } else {
          if (this.nodes[nodeIdx].right === -1) {
            this.nodes.push({ left: -1, right: -1, symbol: -1 });
            this.nodes[nodeIdx].right = this.nodes.length - 1;
          }
          nodeIdx = this.nodes[nodeIdx].right;
        }
      }
      this.nodes[nodeIdx].symbol = i;
    }
  }

  /**
   * 从位流解码一个符号（逐位走树）
   */
  decodeSymbol(br) {
    let nodeIdx = this.root;
    // 最多尝试 15 位（DEFLATE 规范最大码长）
    for (let i = 0; i < 15; i++) {
      if (nodeIdx < 0 || nodeIdx >= this.nodes.length) {
        throw new Error('Invalid Huffman code (bad node)');
      }
      if (this.nodes[nodeIdx].symbol >= 0) {
        return this.nodes[nodeIdx].symbol;
      }
      const bit = br.readBits(1);
      nodeIdx = bit === 0 ? this.nodes[nodeIdx].left : this.nodes[nodeIdx].right;
    }
    if (nodeIdx >= 0 && nodeIdx < this.nodes.length && this.nodes[nodeIdx].symbol >= 0) {
      return this.nodes[nodeIdx].symbol;
    }
    throw new Error('Invalid Huffman code (max depth exceeded)');
  }
}

/**
 * 码长顺序（RFC 1951 第 3.2.7 节）
 */
const LENGTH_ORDER = [16, 17, 18, 0, 8, 7, 9, 6, 10, 5, 11, 4, 12, 3, 13, 2, 14, 1, 15];

/**
 * 长度/距离 基值与额外位数表
 */
const LENGTH_BASE = [];
const LENGTH_EXTRA = [];
const DIST_BASE = [];
const DIST_EXTRA = [];

function initTables() {
  const lengthRanges = [
    [3, 0], [4, 0], [5, 0], [6, 0], [7, 0], [8, 0], [9, 0], [10, 0],
    [11, 1], [13, 1], [15, 1], [17, 1],
    [19, 2], [23, 2], [27, 2], [31, 2],
    [35, 3], [43, 3], [51, 3], [59, 3],
    [67, 4], [83, 4], [99, 4], [115, 4],
    [131, 5], [163, 5], [195, 5], [227, 5],
    [258, 0]
  ];
  for (let i = 0; i < 29; i++) {
    LENGTH_BASE[i] = lengthRanges[i][0];
    LENGTH_EXTRA[i] = lengthRanges[i][1];
  }

  const distRanges = [
    [1, 0], [2, 0], [3, 0], [4, 0],
    [5, 1], [7, 1],
    [9, 2], [13, 2],
    [17, 3], [25, 3],
    [33, 4], [49, 4],
    [65, 5], [97, 5],
    [129, 6], [193, 6],
    [257, 7], [385, 7],
    [513, 8], [769, 8],
    [1025, 9], [1537, 9],
    [2049, 10], [3073, 10],
    [4097, 11], [6145, 11],
    [8193, 12], [12289, 12],
    [16385, 13], [24577, 13]
  ];
  for (let i = 0; i < 30; i++) {
    DIST_BASE[i] = distRanges[i][0];
    DIST_EXTRA[i] = distRanges[i][1];
  }
}

/**
 * 构建固定 Huffman 树 (RFC 1951 第 3.2.6 节)
 */
function buildFixedLiteralTree() {
  const lengths = [];
  for (let i = 0; i <= 143; i++) lengths.push(8);
  for (let i = 144; i <= 255; i++) lengths.push(9);
  for (let i = 256; i <= 279; i++) lengths.push(7);
  for (let i = 280; i <= 287; i++) lengths.push(8);
  const tree = new HuffmanTree();
  tree.build(lengths);
  return tree;
}

function buildFixedDistTree() {
  const lengths = [];
  for (let i = 0; i < 32; i++) lengths.push(5);
  const tree = new HuffmanTree();
  tree.build(lengths);
  return tree;
}

let fixedLiteralTree = null;
let fixedDistTree = null;
let tablesInited = false;

function ensureInit() {
  if (!tablesInited) {
    initTables();
    fixedLiteralTree = buildFixedLiteralTree();
    fixedDistTree = buildFixedDistTree();
    tablesInited = true;
  }
}

/**
 * 解压一个 DEFLATE 块
 */
function inflateBlock(br, output) {
  const bfinal = br.readBits(1);
  const btype = br.readBits(2);

  if (btype === 0) {
    // 无压缩块：跳过剩余位，对齐到字节边界
    br.bitBuf = 0;
    br.bitLen = 0;
    const len = br.readUint16LE();
    const nlen = br.readUint16LE();
    if ((len ^ nlen) !== 0xFFFF) {
      throw new Error('Invalid stored block length: LEN=' + len + ' NLEN=' + nlen);
    }
    for (let i = 0; i < len; i++) {
      output.push(br.readByte());
    }
  } else if (btype === 1) {
    inflateWithTrees(br, output, fixedLiteralTree, fixedDistTree);
  } else if (btype === 2) {
    // 动态 Huffman
    const hlit = br.readBits(5) + 257;
    const hdist = br.readBits(5) + 1;
    const hclen = br.readBits(4) + 4;

    const codeLenLengths = new Array(19).fill(0);
    for (let i = 0; i < hclen; i++) {
      codeLenLengths[LENGTH_ORDER[i]] = br.readBits(3);
    }
    const codeLenTree = new HuffmanTree();
    codeLenTree.build(codeLenLengths);

    // 解码 literal/length 和 distance 的码长
    const allLengths = [];
    while (allLengths.length < hlit + hdist) {
      const sym = codeLenTree.decodeSymbol(br);
      if (sym < 16) {
        allLengths.push(sym);
      } else if (sym === 16) {
        const prev = allLengths[allLengths.length - 1];
        const repeat = br.readBits(2) + 3;
        for (let i = 0; i < repeat; i++) allLengths.push(prev);
      } else if (sym === 17) {
        const repeat = br.readBits(3) + 3;
        for (let i = 0; i < repeat; i++) allLengths.push(0);
      } else {
        const repeat = br.readBits(7) + 11;
        for (let i = 0; i < repeat; i++) allLengths.push(0);
      }
    }

    const litLengths = allLengths.slice(0, hlit);
    const distLengths = allLengths.slice(hlit, hlit + hdist);

    const litTree = new HuffmanTree();
    litTree.build(litLengths);
    const distTree = new HuffmanTree();
    distTree.build(distLengths);

    inflateWithTrees(br, output, litTree, distTree);
  } else {
    throw new Error('Invalid block type: ' + btype);
  }

  return bfinal;
}

/**
 * 使用 Huffman 树解压 LZ77 数据
 */
function inflateWithTrees(br, output, litTree, distTree) {
  while (true) {
    const sym = litTree.decodeSymbol(br);
    if (sym < 0 || sym > 285) {
      throw new Error('Invalid literal/length symbol: ' + sym);
    }

    if (sym < 256) {
      output.push(sym);
    } else if (sym === 256) {
      break;
    } else {
      const lengthIdx = sym - 257;
      let length = LENGTH_BASE[lengthIdx];
      const lengthExtra = LENGTH_EXTRA[lengthIdx];
      if (lengthExtra > 0) {
        length += br.readBits(lengthExtra);
      }

      const distSym = distTree.decodeSymbol(br);
      if (distSym < 0 || distSym > 29) {
        throw new Error('Invalid distance symbol: ' + distSym);
      }
      let dist = DIST_BASE[distSym];
      const distExtra = DIST_EXTRA[distSym];
      if (distExtra > 0) {
        dist += br.readBits(distExtra);
      }

      // 从已有输出中复制 (LZ77 回溯)
      const start = output.length - dist;
      if (start < 0) {
        throw new Error('Invalid distance: ' + dist + ' (output length: ' + output.length + ')');
      }
      for (let i = 0; i < length; i++) {
        output.push(output[start + i]);
      }
    }
  }
}

/**
 * 解压 GZIP 数据
 * @param {Uint8Array} data
 * @returns {Uint8Array}
 */
function gunzip(data) {
  ensureInit();

  const bytes = data instanceof Uint8Array ? data : new Uint8Array(data);

  if (bytes[0] !== 0x1F || bytes[1] !== 0x8B) {
    throw new Error('Not a GZIP stream');
  }
  if (bytes[2] !== 0x08) {
    throw new Error('Unknown compression method');
  }

  const flags = bytes[3];
  let offset = 10;

  if (flags & 0x04) {
    const xlen = bytes[offset] | (bytes[offset + 1] << 8);
    offset += 2 + xlen;
  }
  if (flags & 0x08) {
    while (bytes[offset] !== 0) offset++;
    offset++;
  }
  if (flags & 0x10) {
    while (bytes[offset] !== 0) offset++;
    offset++;
  }
  if (flags & 0x02) {
    offset += 2;
  }

  const deflateData = bytes.slice(offset);
  const br = new BitReader(deflateData.buffer.slice(deflateData.byteOffset, deflateData.byteOffset + deflateData.length));
  const output = [];

  try {
    let bfinal;
    do {
      bfinal = inflateBlock(br, output);
    } while (!bfinal);
  } catch (e) {
    throw new Error('DEFLATE decompression failed: ' + e.message);
  }

  return new Uint8Array(output);
}

/**
 * 解压 GZIP 数据并转为字符串
 */
function gunzipToString(data) {
  const decompressed = gunzip(data);
  let str = '';
  for (let i = 0; i < decompressed.length; i++) {
    str += String.fromCharCode(decompressed[i]);
  }
  return str;
}

module.exports = {
  gunzip,
  gunzipToString
};
