// Meowney cadangan spreadsheet
// Tempel kode ini di Extensions > Apps Script pada Google Spreadsheet milikmu.
function doPost(e) {
  var data = JSON.parse(e.postData.contents);
  if (data.action !== 'backup') return json({ok:false,error:'action'});
  var ss = SpreadsheetApp.getActiveSpreadsheet();
  var sh = ss.getSheetByName('Catatan') || ss.insertSheet('Catatan');
  sh.clear();
  sh.appendRow(['id','toko','tanggal','jam','total','jenis','kategori','bayar','barang','sumber']);
  (data.txs || []).forEach(function(t){
    sh.appendRow([t.id||'',t.store||'',t.date||'',t.time||'',t.total||0,t.type||'expense',t.category||'',t.method||'',t.items||'',t.source||'']);
  });
  var info = ss.getSheetByName('Info') || ss.insertSheet('Info');
  info.clear();
  info.appendRow(['kunci','isi']);
  info.appendRow(['nama', data.name || '']);
  info.appendRow(['bio', data.bio || '']);
  info.appendRow(['money', JSON.stringify(data.money || {})]);
  info.appendRow(['terakhir', new Date().toISOString()]);
  // simpan salinan mentah supaya ambil kembali persis sama
  info.appendRow(['txs', JSON.stringify(data.txs || [])]);
  return json({ok:true,count:(data.txs||[]).length});
}
function doGet(e) {
  if (!e.parameter || e.parameter.action !== 'restore') return json({ok:true,app:'Meowney'});
  var ss = SpreadsheetApp.getActiveSpreadsheet();
  var info = ss.getSheetByName('Info');
  var out = {ok:true,txs:[],money:{}};
  if (info) {
    var rows = info.getDataRange().getValues();
    rows.forEach(function(r){
      if (r[0] === 'txs') out.txs = JSON.parse(r[1] || '[]');
      if (r[0] === 'money') out.money = JSON.parse(r[1] || '{}');
      if (r[0] === 'nama') out.name = r[1];
      if (r[0] === 'bio') out.bio = r[1];
    });
  }
  return json(out);
}
function json(o){return ContentService.createTextOutput(JSON.stringify(o)).setMimeType(ContentService.MimeType.JSON);}
