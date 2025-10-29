const fs = require("fs");
const path = require("path");

if (process.argv.length < 3) {
  console.log("Please provide the path to JSON file as argument.");
  process.exit(1);
}

const filePath = path.resolve(process.argv[2]);
const rawData = fs.readFileSync(filePath, "utf-8");
const data = JSON.parse(rawData);

const { n, k } = data.keys;
let xs = [], ys = [];

for (let key of Object.keys(data)) {
  if (key === "keys") continue;
  if (xs.length >= k) break;
  const base = parseInt(data[key].base);
  const val = data[key].value;
  xs.push(parseInt(key));
  ys.push(parseInt(val, base));
}

const m = k - 1;
let A = Array.from({ length: k }, () => Array(k).fill(0));
let B = ys.slice();

for (let i = 0; i < k; i++) {
  for (let j = 0; j < k; j++) {
    A[i][j] = Math.pow(xs[i], m - j);
  }
}

function gaussianElimination(A, B) {
  const n = B.length;
  for (let i = 0; i < n; i++) {
    let factor = A[i][i];
    for (let j = 0; j < n; j++) A[i][j] /= factor;
    B[i] /= factor;

    for (let k = 0; k < n; k++) {
      if (k === i) continue;
      let ratio = A[k][i];
      for (let j = 0; j < n; j++) A[k][j] -= ratio * A[i][j];
      B[k] -= ratio * B[i];
    }
  }
  return B;
}

const coeff = gaussianElimination(A, B);
console.log("Polynomial coefficients:");
coeff.forEach((c, i) => console.log(`a${i} = ${c.toFixed(2)}`));
