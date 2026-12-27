// The ZXInfo web service's own questions, answered from ZXDB: every entry is already written in the service's JSON
// (Zxdb.served builds them), so this only finds rows and hands them out.

const HEADERS = { 'content-type': 'application/json', 'access-control-allow-origin': '*', 'cache-control': 'public, max-age=3600' };
const MOST = 1000;
/** What a compact answer leaves out, as only the page of one game shows it. */
const ONLY_IN_FULL = ['magazineReferences', 'relatedLinks'];
/** How many each search finds, which costs reading them all; the base only changes by being loaded again. */
const totals = new Map();

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const path = url.pathname.replace(/\/+$/, '');
    const asked = url.searchParams;
    let game;
    if ((game = path.match(/^\/v3\/games\/(\d+)$/))) {
      const row = await env.DB.prepare('SELECT hit FROM hits WHERE id = ?').bind(Number(game[1])).first();
      return row ? new Response(row.hit, { headers: HEADERS }) : answer({ found: false }, 404);
    }
    if (path === '/v3/metadata') {
      const row = await env.DB.prepare('SELECT json FROM metadata').first();
      return new Response(row.json, { headers: HEADERS });
    }
    if (path === '/v3/search') return answer(await search(env.DB, asked));
    return answer({ error: 'Not something this service answers: ' + path }, 404);
  },
};

/** The entries with every word asked in a name they went by, narrowed as asked, the best known first: an order the indexes already keep. */
async function search(db, asked) {
  const words = (asked.get('query') || '').toLowerCase().match(/[\p{L}\p{N}]+/gu) || [];
  const size = Math.min(MOST, Math.max(1, Number(asked.get('size')) || 10));
  const from = Math.max(0, Number(asked.get('offset')) || 0);
  const where = [], values = [];
  if (words.length) {
    where.push('id IN (SELECT rowid FROM found WHERE found MATCH ?)');
    values.push(words.map((word) => '"' + word + '"*').join(' '));
  }
  for (const [parameter, column] of [['machinetype', 'machine'], ['genretype', 'genre'], ['year', 'year']]) {
    if (asked.get(parameter)) {
      where.push(column + ' = ?');
      values.push(column === 'year' ? Number(asked.get(parameter)) : asked.get(parameter));
    }
  }
  const among = ' FROM hits' + (where.length ? ' WHERE ' + where.join(' AND ') : ''), narrowed = [...values];
  const sql = 'SELECT hit' + among + ' ORDER BY ' + (words.length ? 'lower(title) LIKE ? DESC, ' : '') + 'votes DESC, id LIMIT ' + size + ' OFFSET ' + from;
  if (words.length) values.push(words.join(' ') + '%');
  const { results } = await db.prepare(sql).bind(...values).all();
  const hits = results.map((row) => JSON.parse(row.hit));
  if (asked.get('mode') === 'compact') hits.forEach((hit) => ONLY_IN_FULL.forEach((part) => delete hit._source[part]));
  const last = hits.length > 0 && hits.length < size;
  const value = last || !hits.length && !from ? from + hits.length : await total(db, among, narrowed);
  return { took: 0, timed_out: false, hits: { total: { value, relation: 'eq' }, hits } };
}

async function total(db, among, values) {
  const asked = among + JSON.stringify(values);
  if (!totals.has(asked)) totals.set(asked, (await db.prepare(values.length ? 'SELECT count(*) AS n' + among : 'SELECT n FROM counted').bind(...values).first()).n);
  return totals.get(asked);
}

function answer(body, status = 200) {
  return new Response(JSON.stringify(body), { status, headers: HEADERS });
}
