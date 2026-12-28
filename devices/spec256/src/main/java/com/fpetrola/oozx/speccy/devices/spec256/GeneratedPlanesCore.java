/*
 * Copyright (c) 2023-2026 Fernando Damian Petrola
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.fpetrola.oozx.speccy.devices.spec256;

import com.fpetrola.z80.cpu.State;

import static com.fpetrola.oozx.speccy.devices.spec256.Lanes.*;

/** Written by PlanesGenerator from the model's opcode tables. Do not edit: PlanesGeneratorTest writes it again. */
class GeneratedPlanesCore extends PlanesCore {
  GeneratedPlanesCore(State machine, Planes planes, Alignment alignment) {
    super(machine, planes, alignment);
  }

  void run(int pc) {
    table(pc, peek(pc));
  }

  private void tableCB(int pc, int opcode) {
    switch (opcode) {
      case 0x00 -> instruction179(pc);
      case 0x01 -> instruction180(pc);
      case 0x02 -> instruction181(pc);
      case 0x03 -> instruction182(pc);
      case 0x04 -> instruction183(pc);
      case 0x05 -> instruction184(pc);
      case 0x06 -> instruction185(pc);
      case 0x07 -> instruction6(pc);
      case 0x08 -> instruction186(pc);
      case 0x09 -> instruction187(pc);
      case 0x0A -> instruction188(pc);
      case 0x0B -> instruction189(pc);
      case 0x0C -> instruction190(pc);
      case 0x0D -> instruction191(pc);
      case 0x0E -> instruction192(pc);
      case 0x0F -> instruction14(pc);
      case 0x10 -> instruction193(pc);
      case 0x11 -> instruction194(pc);
      case 0x12 -> instruction195(pc);
      case 0x13 -> instruction196(pc);
      case 0x14 -> instruction197(pc);
      case 0x15 -> instruction198(pc);
      case 0x16 -> instruction199(pc);
      case 0x17 -> instruction21(pc);
      case 0x18 -> instruction200(pc);
      case 0x19 -> instruction201(pc);
      case 0x1A -> instruction202(pc);
      case 0x1B -> instruction203(pc);
      case 0x1C -> instruction204(pc);
      case 0x1D -> instruction205(pc);
      case 0x1E -> instruction206(pc);
      case 0x1F -> instruction28(pc);
      case 0x20 -> instruction207(pc);
      case 0x21 -> instruction208(pc);
      case 0x22 -> instruction209(pc);
      case 0x23 -> instruction210(pc);
      case 0x24 -> instruction211(pc);
      case 0x25 -> instruction212(pc);
      case 0x26 -> instruction213(pc);
      case 0x27 -> instruction214(pc);
      case 0x28 -> instruction215(pc);
      case 0x29 -> instruction216(pc);
      case 0x2A -> instruction217(pc);
      case 0x2B -> instruction218(pc);
      case 0x2C -> instruction219(pc);
      case 0x2D -> instruction220(pc);
      case 0x2E -> instruction221(pc);
      case 0x2F -> instruction222(pc);
      case 0x30 -> instruction223(pc);
      case 0x31 -> instruction224(pc);
      case 0x32 -> instruction225(pc);
      case 0x33 -> instruction226(pc);
      case 0x34 -> instruction227(pc);
      case 0x35 -> instruction228(pc);
      case 0x36 -> instruction229(pc);
      case 0x37 -> instruction230(pc);
      case 0x38 -> instruction231(pc);
      case 0x39 -> instruction232(pc);
      case 0x3A -> instruction233(pc);
      case 0x3B -> instruction234(pc);
      case 0x3C -> instruction235(pc);
      case 0x3D -> instruction236(pc);
      case 0x3E -> instruction237(pc);
      case 0x3F -> instruction238(pc);
      case 0x40, 0x41, 0x42, 0x43, 0x44, 0x45, 0x46, 0x47, 0x48, 0x49, 0x4A, 0x4B, 0x4C, 0x4D, 0x4E, 0x4F, 0x50, 0x51, 0x52, 0x53, 0x54, 0x55, 0x56, 0x57, 0x58, 0x59, 0x5A, 0x5B, 0x5C, 0x5D, 0x5E, 0x5F, 0x60, 0x61, 0x62, 0x63, 0x64, 0x65, 0x66, 0x67, 0x68, 0x69, 0x6A, 0x6B, 0x6C, 0x6D, 0x6E, 0x6F, 0x70, 0x71, 0x72, 0x73, 0x74, 0x75, 0x76, 0x77, 0x78, 0x79, 0x7A, 0x7B, 0x7C, 0x7D, 0x7E, 0x7F -> {}
      case 0x80 -> instruction239(pc);
      case 0x81 -> instruction240(pc);
      case 0x82 -> instruction241(pc);
      case 0x83 -> instruction242(pc);
      case 0x84 -> instruction243(pc);
      case 0x85 -> instruction244(pc);
      case 0x86 -> instruction245(pc);
      case 0x87 -> instruction246(pc);
      case 0x88 -> instruction247(pc);
      case 0x89 -> instruction248(pc);
      case 0x8A -> instruction249(pc);
      case 0x8B -> instruction250(pc);
      case 0x8C -> instruction251(pc);
      case 0x8D -> instruction252(pc);
      case 0x8E -> instruction253(pc);
      case 0x8F -> instruction254(pc);
      case 0x90 -> instruction255(pc);
      case 0x91 -> instruction256(pc);
      case 0x92 -> instruction257(pc);
      case 0x93 -> instruction258(pc);
      case 0x94 -> instruction259(pc);
      case 0x95 -> instruction260(pc);
      case 0x96 -> instruction261(pc);
      case 0x97 -> instruction262(pc);
      case 0x98 -> instruction263(pc);
      case 0x99 -> instruction264(pc);
      case 0x9A -> instruction265(pc);
      case 0x9B -> instruction266(pc);
      case 0x9C -> instruction267(pc);
      case 0x9D -> instruction268(pc);
      case 0x9E -> instruction269(pc);
      case 0x9F -> instruction270(pc);
      case 0xA0 -> instruction271(pc);
      case 0xA1 -> instruction272(pc);
      case 0xA2 -> instruction273(pc);
      case 0xA3 -> instruction274(pc);
      case 0xA4 -> instruction275(pc);
      case 0xA5 -> instruction276(pc);
      case 0xA6 -> instruction277(pc);
      case 0xA7 -> instruction278(pc);
      case 0xA8 -> instruction279(pc);
      case 0xA9 -> instruction280(pc);
      case 0xAA -> instruction281(pc);
      case 0xAB -> instruction282(pc);
      case 0xAC -> instruction283(pc);
      case 0xAD -> instruction284(pc);
      case 0xAE -> instruction285(pc);
      case 0xAF -> instruction286(pc);
      case 0xB0 -> instruction287(pc);
      case 0xB1 -> instruction288(pc);
      case 0xB2 -> instruction289(pc);
      case 0xB3 -> instruction290(pc);
      case 0xB4 -> instruction291(pc);
      case 0xB5 -> instruction292(pc);
      case 0xB6 -> instruction293(pc);
      case 0xB7 -> instruction294(pc);
      case 0xB8 -> instruction295(pc);
      case 0xB9 -> instruction296(pc);
      case 0xBA -> instruction297(pc);
      case 0xBB -> instruction298(pc);
      case 0xBC -> instruction299(pc);
      case 0xBD -> instruction300(pc);
      case 0xBE -> instruction301(pc);
      case 0xBF -> instruction302(pc);
      case 0xC0 -> instruction303(pc);
      case 0xC1 -> instruction304(pc);
      case 0xC2 -> instruction305(pc);
      case 0xC3 -> instruction306(pc);
      case 0xC4 -> instruction307(pc);
      case 0xC5 -> instruction308(pc);
      case 0xC6 -> instruction309(pc);
      case 0xC7 -> instruction310(pc);
      case 0xC8 -> instruction311(pc);
      case 0xC9 -> instruction312(pc);
      case 0xCA -> instruction313(pc);
      case 0xCB -> instruction314(pc);
      case 0xCC -> instruction315(pc);
      case 0xCD -> instruction316(pc);
      case 0xCE -> instruction317(pc);
      case 0xCF -> instruction318(pc);
      case 0xD0 -> instruction319(pc);
      case 0xD1 -> instruction320(pc);
      case 0xD2 -> instruction321(pc);
      case 0xD3 -> instruction322(pc);
      case 0xD4 -> instruction323(pc);
      case 0xD5 -> instruction324(pc);
      case 0xD6 -> instruction325(pc);
      case 0xD7 -> instruction326(pc);
      case 0xD8 -> instruction327(pc);
      case 0xD9 -> instruction328(pc);
      case 0xDA -> instruction329(pc);
      case 0xDB -> instruction330(pc);
      case 0xDC -> instruction331(pc);
      case 0xDD -> instruction332(pc);
      case 0xDE -> instruction333(pc);
      case 0xDF -> instruction334(pc);
      case 0xE0 -> instruction335(pc);
      case 0xE1 -> instruction336(pc);
      case 0xE2 -> instruction337(pc);
      case 0xE3 -> instruction338(pc);
      case 0xE4 -> instruction339(pc);
      case 0xE5 -> instruction340(pc);
      case 0xE6 -> instruction341(pc);
      case 0xE7 -> instruction342(pc);
      case 0xE8 -> instruction343(pc);
      case 0xE9 -> instruction344(pc);
      case 0xEA -> instruction345(pc);
      case 0xEB -> instruction346(pc);
      case 0xEC -> instruction347(pc);
      case 0xED -> instruction348(pc);
      case 0xEE -> instruction349(pc);
      case 0xEF -> instruction350(pc);
      case 0xF0 -> instruction351(pc);
      case 0xF1 -> instruction352(pc);
      case 0xF2 -> instruction353(pc);
      case 0xF3 -> instruction354(pc);
      case 0xF4 -> instruction355(pc);
      case 0xF5 -> instruction356(pc);
      case 0xF6 -> instruction357(pc);
      case 0xF7 -> instruction358(pc);
      case 0xF8 -> instruction359(pc);
      case 0xF9 -> instruction360(pc);
      case 0xFA -> instruction361(pc);
      case 0xFB -> instruction362(pc);
      case 0xFC -> instruction363(pc);
      case 0xFD -> instruction364(pc);
      case 0xFE -> instruction365(pc);
      case 0xFF -> instruction366(pc);
    }
  }

  private void tableDDCB(int pc, int opcode) {
    switch (opcode) {
      case 0x00 -> instruction466(pc);
      case 0x01 -> instruction467(pc);
      case 0x02 -> instruction468(pc);
      case 0x03 -> instruction469(pc);
      case 0x04 -> instruction470(pc);
      case 0x05 -> instruction471(pc);
      case 0x06 -> instruction472(pc);
      case 0x07 -> instruction473(pc);
      case 0x08 -> instruction474(pc);
      case 0x09 -> instruction475(pc);
      case 0x0A -> instruction476(pc);
      case 0x0B -> instruction477(pc);
      case 0x0C -> instruction478(pc);
      case 0x0D -> instruction479(pc);
      case 0x0E -> instruction480(pc);
      case 0x0F -> instruction481(pc);
      case 0x10 -> instruction482(pc);
      case 0x11 -> instruction483(pc);
      case 0x12 -> instruction484(pc);
      case 0x13 -> instruction485(pc);
      case 0x14 -> instruction486(pc);
      case 0x15 -> instruction487(pc);
      case 0x16 -> instruction488(pc);
      case 0x17 -> instruction489(pc);
      case 0x18 -> instruction490(pc);
      case 0x19 -> instruction491(pc);
      case 0x1A -> instruction492(pc);
      case 0x1B -> instruction493(pc);
      case 0x1C -> instruction494(pc);
      case 0x1D -> instruction495(pc);
      case 0x1E -> instruction496(pc);
      case 0x1F -> instruction497(pc);
      case 0x20 -> instruction498(pc);
      case 0x21 -> instruction499(pc);
      case 0x22 -> instruction500(pc);
      case 0x23 -> instruction501(pc);
      case 0x24 -> instruction502(pc);
      case 0x25 -> instruction503(pc);
      case 0x26 -> instruction504(pc);
      case 0x27 -> instruction505(pc);
      case 0x28 -> instruction506(pc);
      case 0x29 -> instruction507(pc);
      case 0x2A -> instruction508(pc);
      case 0x2B -> instruction509(pc);
      case 0x2C -> instruction510(pc);
      case 0x2D -> instruction511(pc);
      case 0x2E -> instruction512(pc);
      case 0x2F -> instruction513(pc);
      case 0x30 -> instruction514(pc);
      case 0x31 -> instruction515(pc);
      case 0x32 -> instruction516(pc);
      case 0x33 -> instruction517(pc);
      case 0x34 -> instruction518(pc);
      case 0x35 -> instruction519(pc);
      case 0x36 -> instruction520(pc);
      case 0x37 -> instruction521(pc);
      case 0x38 -> instruction522(pc);
      case 0x39 -> instruction523(pc);
      case 0x3A -> instruction524(pc);
      case 0x3B -> instruction525(pc);
      case 0x3C -> instruction526(pc);
      case 0x3D -> instruction527(pc);
      case 0x3E -> instruction528(pc);
      case 0x3F -> instruction529(pc);
      case 0x40, 0x41, 0x42, 0x43, 0x44, 0x45, 0x46, 0x47, 0x48, 0x49, 0x4A, 0x4B, 0x4C, 0x4D, 0x4E, 0x4F, 0x50, 0x51, 0x52, 0x53, 0x54, 0x55, 0x56, 0x57, 0x58, 0x59, 0x5A, 0x5B, 0x5C, 0x5D, 0x5E, 0x5F, 0x60, 0x61, 0x62, 0x63, 0x64, 0x65, 0x66, 0x67, 0x68, 0x69, 0x6A, 0x6B, 0x6C, 0x6D, 0x6E, 0x6F, 0x70, 0x71, 0x72, 0x73, 0x74, 0x75, 0x76, 0x77, 0x78, 0x79, 0x7A, 0x7B, 0x7C, 0x7D, 0x7E, 0x7F -> {}
      case 0x80 -> instruction530(pc);
      case 0x81 -> instruction531(pc);
      case 0x82 -> instruction532(pc);
      case 0x83 -> instruction533(pc);
      case 0x84 -> instruction534(pc);
      case 0x85 -> instruction535(pc);
      case 0x86 -> instruction536(pc);
      case 0x87 -> instruction537(pc);
      case 0x88 -> instruction538(pc);
      case 0x89 -> instruction539(pc);
      case 0x8A -> instruction540(pc);
      case 0x8B -> instruction541(pc);
      case 0x8C -> instruction542(pc);
      case 0x8D -> instruction543(pc);
      case 0x8E -> instruction544(pc);
      case 0x8F -> instruction545(pc);
      case 0x90 -> instruction546(pc);
      case 0x91 -> instruction547(pc);
      case 0x92 -> instruction548(pc);
      case 0x93 -> instruction549(pc);
      case 0x94 -> instruction550(pc);
      case 0x95 -> instruction551(pc);
      case 0x96 -> instruction552(pc);
      case 0x97 -> instruction553(pc);
      case 0x98 -> instruction554(pc);
      case 0x99 -> instruction555(pc);
      case 0x9A -> instruction556(pc);
      case 0x9B -> instruction557(pc);
      case 0x9C -> instruction558(pc);
      case 0x9D -> instruction559(pc);
      case 0x9E -> instruction560(pc);
      case 0x9F -> instruction561(pc);
      case 0xA0 -> instruction562(pc);
      case 0xA1 -> instruction563(pc);
      case 0xA2 -> instruction564(pc);
      case 0xA3 -> instruction565(pc);
      case 0xA4 -> instruction566(pc);
      case 0xA5 -> instruction567(pc);
      case 0xA6 -> instruction568(pc);
      case 0xA7 -> instruction569(pc);
      case 0xA8 -> instruction570(pc);
      case 0xA9 -> instruction571(pc);
      case 0xAA -> instruction572(pc);
      case 0xAB -> instruction573(pc);
      case 0xAC -> instruction574(pc);
      case 0xAD -> instruction575(pc);
      case 0xAE -> instruction576(pc);
      case 0xAF -> instruction577(pc);
      case 0xB0 -> instruction578(pc);
      case 0xB1 -> instruction579(pc);
      case 0xB2 -> instruction580(pc);
      case 0xB3 -> instruction581(pc);
      case 0xB4 -> instruction582(pc);
      case 0xB5 -> instruction583(pc);
      case 0xB6 -> instruction584(pc);
      case 0xB7 -> instruction585(pc);
      case 0xB8 -> instruction586(pc);
      case 0xB9 -> instruction587(pc);
      case 0xBA -> instruction588(pc);
      case 0xBB -> instruction589(pc);
      case 0xBC -> instruction590(pc);
      case 0xBD -> instruction591(pc);
      case 0xBE -> instruction592(pc);
      case 0xBF -> instruction593(pc);
      case 0xC0 -> instruction594(pc);
      case 0xC1 -> instruction595(pc);
      case 0xC2 -> instruction596(pc);
      case 0xC3 -> instruction597(pc);
      case 0xC4 -> instruction598(pc);
      case 0xC5 -> instruction599(pc);
      case 0xC6 -> instruction600(pc);
      case 0xC7 -> instruction601(pc);
      case 0xC8 -> instruction602(pc);
      case 0xC9 -> instruction603(pc);
      case 0xCA -> instruction604(pc);
      case 0xCB -> instruction605(pc);
      case 0xCC -> instruction606(pc);
      case 0xCD -> instruction607(pc);
      case 0xCE -> instruction608(pc);
      case 0xCF -> instruction609(pc);
      case 0xD0 -> instruction610(pc);
      case 0xD1 -> instruction611(pc);
      case 0xD2 -> instruction612(pc);
      case 0xD3 -> instruction613(pc);
      case 0xD4 -> instruction614(pc);
      case 0xD5 -> instruction615(pc);
      case 0xD6 -> instruction616(pc);
      case 0xD7 -> instruction617(pc);
      case 0xD8 -> instruction618(pc);
      case 0xD9 -> instruction619(pc);
      case 0xDA -> instruction620(pc);
      case 0xDB -> instruction621(pc);
      case 0xDC -> instruction622(pc);
      case 0xDD -> instruction623(pc);
      case 0xDE -> instruction624(pc);
      case 0xDF -> instruction625(pc);
      case 0xE0 -> instruction626(pc);
      case 0xE1 -> instruction627(pc);
      case 0xE2 -> instruction628(pc);
      case 0xE3 -> instruction629(pc);
      case 0xE4 -> instruction630(pc);
      case 0xE5 -> instruction631(pc);
      case 0xE6 -> instruction632(pc);
      case 0xE7 -> instruction633(pc);
      case 0xE8 -> instruction634(pc);
      case 0xE9 -> instruction635(pc);
      case 0xEA -> instruction636(pc);
      case 0xEB -> instruction637(pc);
      case 0xEC -> instruction638(pc);
      case 0xED -> instruction639(pc);
      case 0xEE -> instruction640(pc);
      case 0xEF -> instruction641(pc);
      case 0xF0 -> instruction642(pc);
      case 0xF1 -> instruction643(pc);
      case 0xF2 -> instruction644(pc);
      case 0xF3 -> instruction645(pc);
      case 0xF4 -> instruction646(pc);
      case 0xF5 -> instruction647(pc);
      case 0xF6 -> instruction648(pc);
      case 0xF7 -> instruction649(pc);
      case 0xF8 -> instruction650(pc);
      case 0xF9 -> instruction651(pc);
      case 0xFA -> instruction652(pc);
      case 0xFB -> instruction653(pc);
      case 0xFC -> instruction654(pc);
      case 0xFD -> instruction655(pc);
      case 0xFE -> instruction656(pc);
      case 0xFF -> instruction657(pc);
    }
  }

  private void tableDD(int pc, int opcode) {
    switch (opcode) {
      case 0x00, 0x18, 0x20, 0x28, 0x30, 0x31, 0x33, 0x38, 0x3B, 0x40, 0x49, 0x52, 0x5B, 0x64, 0x6D, 0x76, 0x7F, 0xC0, 0xC2, 0xC3, 0xC8, 0xC9, 0xCA, 0xD0, 0xD2, 0xD3, 0xD8, 0xDA, 0xDD, 0xE0, 0xE2, 0xE8, 0xE9, 0xEA, 0xED, 0xF0, 0xF2, 0xF3, 0xF8, 0xF9, 0xFA, 0xFB, 0xFD -> {}
      case 0x01 -> instruction377(pc);
      case 0x02 -> instruction1(pc);
      case 0x03 -> instruction2(pc);
      case 0x04 -> instruction3(pc);
      case 0x05, 0x10 -> instruction4(pc);
      case 0x06 -> instruction378(pc);
      case 0x07 -> instruction6(pc);
      case 0x08 -> instruction7(pc);
      case 0x09 -> instruction379(pc);
      case 0x0A -> instruction9(pc);
      case 0x0B -> instruction10(pc);
      case 0x0C -> instruction11(pc);
      case 0x0D -> instruction12(pc);
      case 0x0E -> instruction380(pc);
      case 0x0F -> instruction14(pc);
      case 0x11 -> instruction381(pc);
      case 0x12 -> instruction16(pc);
      case 0x13 -> instruction17(pc);
      case 0x14 -> instruction18(pc);
      case 0x15 -> instruction19(pc);
      case 0x16 -> instruction382(pc);
      case 0x17 -> instruction21(pc);
      case 0x19 -> instruction383(pc);
      case 0x1A -> instruction23(pc);
      case 0x1B -> instruction24(pc);
      case 0x1C -> instruction25(pc);
      case 0x1D -> instruction26(pc);
      case 0x1E -> instruction384(pc);
      case 0x1F -> instruction28(pc);
      case 0x21 -> instruction385(pc);
      case 0x22 -> instruction386(pc);
      case 0x23 -> instruction387(pc);
      case 0x24 -> instruction388(pc);
      case 0x25 -> instruction389(pc);
      case 0x26 -> instruction390(pc);
      case 0x27 -> instruction35(pc);
      case 0x29 -> instruction391(pc);
      case 0x2A -> instruction392(pc);
      case 0x2B -> instruction393(pc);
      case 0x2C -> instruction394(pc);
      case 0x2D -> instruction395(pc);
      case 0x2E -> instruction396(pc);
      case 0x2F -> instruction42(pc);
      case 0x32 -> instruction397(pc);
      case 0x34 -> instruction398(pc);
      case 0x35 -> instruction399(pc);
      case 0x36 -> instruction400(pc);
      case 0x37 -> instruction47(pc);
      case 0x39 -> instruction401(pc);
      case 0x3A -> instruction402(pc);
      case 0x3C -> instruction50(pc);
      case 0x3D -> instruction51(pc);
      case 0x3E -> instruction403(pc);
      case 0x3F -> instruction53(pc);
      case 0x41 -> instruction54(pc);
      case 0x42 -> instruction55(pc);
      case 0x43 -> instruction56(pc);
      case 0x44 -> instruction404(pc);
      case 0x45 -> instruction405(pc);
      case 0x46 -> instruction406(pc);
      case 0x47 -> instruction60(pc);
      case 0x48 -> instruction61(pc);
      case 0x4A -> instruction62(pc);
      case 0x4B -> instruction63(pc);
      case 0x4C -> instruction407(pc);
      case 0x4D -> instruction408(pc);
      case 0x4E -> instruction409(pc);
      case 0x4F -> instruction67(pc);
      case 0x50 -> instruction68(pc);
      case 0x51 -> instruction69(pc);
      case 0x53 -> instruction70(pc);
      case 0x54 -> instruction410(pc);
      case 0x55 -> instruction411(pc);
      case 0x56 -> instruction412(pc);
      case 0x57 -> instruction74(pc);
      case 0x58 -> instruction75(pc);
      case 0x59 -> instruction76(pc);
      case 0x5A -> instruction77(pc);
      case 0x5C -> instruction413(pc);
      case 0x5D -> instruction414(pc);
      case 0x5E -> instruction415(pc);
      case 0x5F -> instruction81(pc);
      case 0x60 -> instruction416(pc);
      case 0x61 -> instruction417(pc);
      case 0x62 -> instruction418(pc);
      case 0x63 -> instruction419(pc);
      case 0x65 -> instruction420(pc);
      case 0x66 -> instruction421(pc);
      case 0x67 -> instruction422(pc);
      case 0x68 -> instruction423(pc);
      case 0x69 -> instruction424(pc);
      case 0x6A -> instruction425(pc);
      case 0x6B -> instruction426(pc);
      case 0x6C -> instruction427(pc);
      case 0x6E -> instruction428(pc);
      case 0x6F -> instruction429(pc);
      case 0x70 -> instruction430(pc);
      case 0x71 -> instruction431(pc);
      case 0x72 -> instruction432(pc);
      case 0x73 -> instruction433(pc);
      case 0x74 -> instruction434(pc);
      case 0x75 -> instruction435(pc);
      case 0x77 -> instruction436(pc);
      case 0x78 -> instruction103(pc);
      case 0x79 -> instruction104(pc);
      case 0x7A -> instruction105(pc);
      case 0x7B -> instruction106(pc);
      case 0x7C -> instruction437(pc);
      case 0x7D -> instruction438(pc);
      case 0x7E -> instruction439(pc);
      case 0x80 -> instruction110(pc);
      case 0x81 -> instruction111(pc);
      case 0x82 -> instruction112(pc);
      case 0x83 -> instruction113(pc);
      case 0x84 -> instruction440(pc);
      case 0x85 -> instruction441(pc);
      case 0x86 -> instruction442(pc);
      case 0x87 -> instruction117(pc);
      case 0x88 -> instruction118(pc);
      case 0x89 -> instruction119(pc);
      case 0x8A -> instruction120(pc);
      case 0x8B -> instruction121(pc);
      case 0x8C -> instruction443(pc);
      case 0x8D -> instruction444(pc);
      case 0x8E -> instruction445(pc);
      case 0x8F -> instruction125(pc);
      case 0x90 -> instruction126(pc);
      case 0x91 -> instruction127(pc);
      case 0x92 -> instruction128(pc);
      case 0x93 -> instruction129(pc);
      case 0x94 -> instruction446(pc);
      case 0x95 -> instruction447(pc);
      case 0x96 -> instruction448(pc);
      case 0x97 -> instruction133(pc);
      case 0x98 -> instruction134(pc);
      case 0x99 -> instruction135(pc);
      case 0x9A -> instruction136(pc);
      case 0x9B -> instruction137(pc);
      case 0x9C -> instruction449(pc);
      case 0x9D -> instruction450(pc);
      case 0x9E -> instruction451(pc);
      case 0x9F -> instruction141(pc);
      case 0xA0 -> instruction142(pc);
      case 0xA1 -> instruction143(pc);
      case 0xA2 -> instruction144(pc);
      case 0xA3 -> instruction145(pc);
      case 0xA4 -> instruction452(pc);
      case 0xA5 -> instruction453(pc);
      case 0xA6 -> instruction454(pc);
      case 0xA7 -> instruction149(pc);
      case 0xA8 -> instruction150(pc);
      case 0xA9 -> instruction151(pc);
      case 0xAA -> instruction152(pc);
      case 0xAB -> instruction153(pc);
      case 0xAC -> instruction455(pc);
      case 0xAD -> instruction456(pc);
      case 0xAE -> instruction457(pc);
      case 0xAF -> instruction157(pc);
      case 0xB0 -> instruction158(pc);
      case 0xB1 -> instruction159(pc);
      case 0xB2 -> instruction160(pc);
      case 0xB3 -> instruction161(pc);
      case 0xB4 -> instruction458(pc);
      case 0xB5 -> instruction459(pc);
      case 0xB6 -> instruction460(pc);
      case 0xB7 -> instruction165(pc);
      case 0xB8 -> instruction166(pc);
      case 0xB9 -> instruction167(pc);
      case 0xBA -> instruction168(pc);
      case 0xBB -> instruction169(pc);
      case 0xBC -> instruction461(pc);
      case 0xBD -> instruction462(pc);
      case 0xBE -> instruction463(pc);
      case 0xBF -> instruction173(pc);
      case 0xC1 -> instruction174(pc);
      case 0xC4 -> instruction464(pc);
      case 0xC5 -> instruction176(pc);
      case 0xC6 -> instruction465(pc);
      case 0xC7, 0xCF, 0xD7, 0xDF, 0xE7, 0xEF, 0xF7, 0xFF -> instruction178(pc);
      case 0xCB -> tableDDCB(pc, peek(pc + 3));
      case 0xCC -> instruction658(pc);
      case 0xCD -> instruction659(pc);
      case 0xCE -> instruction660(pc);
      case 0xD1 -> instruction370(pc);
      case 0xD4 -> instruction661(pc);
      case 0xD5 -> instruction372(pc);
      case 0xD6 -> instruction662(pc);
      case 0xD9 -> instruction374(pc);
      case 0xDB -> instruction375(pc);
      case 0xDC -> instruction663(pc);
      case 0xDE -> instruction664(pc);
      case 0xE1 -> instruction665(pc);
      case 0xE3 -> instruction666(pc);
      case 0xE4 -> instruction667(pc);
      case 0xE5 -> instruction668(pc);
      case 0xE6 -> instruction669(pc);
      case 0xEB -> instruction670(pc);
      case 0xEC -> instruction671(pc);
      case 0xEE -> instruction672(pc);
      case 0xF1 -> instruction673(pc);
      case 0xF4 -> instruction674(pc);
      case 0xF5 -> instruction675(pc);
      case 0xF6 -> instruction676(pc);
      case 0xFC -> instruction677(pc);
      case 0xFE -> instruction678(pc);
    }
  }

  private void tableED(int pc, int opcode) {
    switch (opcode) {
      case 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F, 0x10, 0x11, 0x12, 0x13, 0x14, 0x15, 0x16, 0x17, 0x18, 0x19, 0x1A, 0x1B, 0x1C, 0x1D, 0x1E, 0x1F, 0x20, 0x21, 0x22, 0x23, 0x24, 0x25, 0x26, 0x27, 0x28, 0x29, 0x2A, 0x2B, 0x2C, 0x2D, 0x2E, 0x2F, 0x30, 0x31, 0x32, 0x33, 0x34, 0x35, 0x36, 0x37, 0x38, 0x39, 0x3A, 0x3B, 0x3C, 0x3D, 0x3E, 0x3F, 0x41, 0x45, 0x46, 0x47, 0x49, 0x4D, 0x4E, 0x4F, 0x51, 0x55, 0x56, 0x59, 0x5D, 0x5E, 0x61, 0x65, 0x66, 0x69, 0x6D, 0x6E, 0x71, 0x75, 0x76, 0x77, 0x79, 0x7B, 0x7D, 0x7E, 0x7F, 0x80, 0x81, 0x82, 0x83, 0x84, 0x85, 0x86, 0x87, 0x88, 0x89, 0x8A, 0x8B, 0x8C, 0x8D, 0x8E, 0x8F, 0x90, 0x91, 0x92, 0x93, 0x94, 0x95, 0x96, 0x97, 0x98, 0x99, 0x9A, 0x9B, 0x9C, 0x9D, 0x9E, 0x9F, 0xA4, 0xA5, 0xA6, 0xA7, 0xAC, 0xAD, 0xAE, 0xAF, 0xB4, 0xB5, 0xB6, 0xB7, 0xBC, 0xBD, 0xBE, 0xBF, 0xC0, 0xC1, 0xC2, 0xC3, 0xC4, 0xC5, 0xC6, 0xC7, 0xC8, 0xC9, 0xCA, 0xCB, 0xCC, 0xCD, 0xCE, 0xCF, 0xD0, 0xD1, 0xD2, 0xD3, 0xD4, 0xD5, 0xD6, 0xD7, 0xD8, 0xD9, 0xDA, 0xDB, 0xDC, 0xDD, 0xDE, 0xDF, 0xE0, 0xE1, 0xE2, 0xE3, 0xE4, 0xE5, 0xE6, 0xE7, 0xE8, 0xE9, 0xEA, 0xEB, 0xEC, 0xED, 0xEE, 0xEF, 0xF0, 0xF1, 0xF2, 0xF3, 0xF4, 0xF5, 0xF6, 0xF7, 0xF8, 0xF9, 0xFA, 0xFB, 0xFC, 0xFD, 0xFE, 0xFF -> {}
      case 0x40 -> instruction686(pc);
      case 0x42 -> instruction687(pc);
      case 0x43 -> instruction688(pc);
      case 0x44, 0x4C, 0x54, 0x5C, 0x64, 0x6C, 0x74, 0x7C -> instruction689(pc);
      case 0x48 -> instruction690(pc);
      case 0x4A -> instruction691(pc);
      case 0x4B -> instruction692(pc);
      case 0x50 -> instruction693(pc);
      case 0x52 -> instruction694(pc);
      case 0x53 -> instruction695(pc);
      case 0x57 -> instruction696(pc);
      case 0x58 -> instruction697(pc);
      case 0x5A -> instruction698(pc);
      case 0x5B -> instruction699(pc);
      case 0x5F -> instruction700(pc);
      case 0x60 -> instruction701(pc);
      case 0x62 -> instruction702(pc);
      case 0x63 -> instruction703(pc);
      case 0x67 -> instruction704(pc);
      case 0x68 -> instruction705(pc);
      case 0x6A -> instruction706(pc);
      case 0x6B -> instruction707(pc);
      case 0x6F -> instruction708(pc);
      case 0x70 -> instruction709(pc);
      case 0x72 -> instruction710(pc);
      case 0x73 -> instruction711(pc);
      case 0x78 -> instruction375(pc);
      case 0x7A -> instruction712(pc);
      case 0xA0, 0xB0 -> instruction713(pc);
      case 0xA1, 0xB1 -> instruction714(pc);
      case 0xA2, 0xB2 -> instruction715(pc);
      case 0xA3, 0xB3 -> instruction716(pc);
      case 0xA8, 0xB8 -> instruction717(pc);
      case 0xA9, 0xB9 -> instruction718(pc);
      case 0xAA, 0xBA -> instruction719(pc);
      case 0xAB, 0xBB -> instruction720(pc);
    }
  }

  private void tableFDCB(int pc, int opcode) {
    switch (opcode) {
      case 0x00 -> instruction803(pc);
      case 0x01 -> instruction804(pc);
      case 0x02 -> instruction805(pc);
      case 0x03 -> instruction806(pc);
      case 0x04 -> instruction807(pc);
      case 0x05 -> instruction808(pc);
      case 0x06 -> instruction809(pc);
      case 0x07 -> instruction810(pc);
      case 0x08 -> instruction811(pc);
      case 0x09 -> instruction812(pc);
      case 0x0A -> instruction813(pc);
      case 0x0B -> instruction814(pc);
      case 0x0C -> instruction815(pc);
      case 0x0D -> instruction816(pc);
      case 0x0E -> instruction817(pc);
      case 0x0F -> instruction818(pc);
      case 0x10 -> instruction819(pc);
      case 0x11 -> instruction820(pc);
      case 0x12 -> instruction821(pc);
      case 0x13 -> instruction822(pc);
      case 0x14 -> instruction823(pc);
      case 0x15 -> instruction824(pc);
      case 0x16 -> instruction825(pc);
      case 0x17 -> instruction826(pc);
      case 0x18 -> instruction827(pc);
      case 0x19 -> instruction828(pc);
      case 0x1A -> instruction829(pc);
      case 0x1B -> instruction830(pc);
      case 0x1C -> instruction831(pc);
      case 0x1D -> instruction832(pc);
      case 0x1E -> instruction833(pc);
      case 0x1F -> instruction834(pc);
      case 0x20 -> instruction835(pc);
      case 0x21 -> instruction836(pc);
      case 0x22 -> instruction837(pc);
      case 0x23 -> instruction838(pc);
      case 0x24 -> instruction839(pc);
      case 0x25 -> instruction840(pc);
      case 0x26 -> instruction841(pc);
      case 0x27 -> instruction842(pc);
      case 0x28 -> instruction843(pc);
      case 0x29 -> instruction844(pc);
      case 0x2A -> instruction845(pc);
      case 0x2B -> instruction846(pc);
      case 0x2C -> instruction847(pc);
      case 0x2D -> instruction848(pc);
      case 0x2E -> instruction849(pc);
      case 0x2F -> instruction850(pc);
      case 0x30 -> instruction851(pc);
      case 0x31 -> instruction852(pc);
      case 0x32 -> instruction853(pc);
      case 0x33 -> instruction854(pc);
      case 0x34 -> instruction855(pc);
      case 0x35 -> instruction856(pc);
      case 0x36 -> instruction857(pc);
      case 0x37 -> instruction858(pc);
      case 0x38 -> instruction859(pc);
      case 0x39 -> instruction860(pc);
      case 0x3A -> instruction861(pc);
      case 0x3B -> instruction862(pc);
      case 0x3C -> instruction863(pc);
      case 0x3D -> instruction864(pc);
      case 0x3E -> instruction865(pc);
      case 0x3F -> instruction866(pc);
      case 0x40, 0x41, 0x42, 0x43, 0x44, 0x45, 0x46, 0x47, 0x48, 0x49, 0x4A, 0x4B, 0x4C, 0x4D, 0x4E, 0x4F, 0x50, 0x51, 0x52, 0x53, 0x54, 0x55, 0x56, 0x57, 0x58, 0x59, 0x5A, 0x5B, 0x5C, 0x5D, 0x5E, 0x5F, 0x60, 0x61, 0x62, 0x63, 0x64, 0x65, 0x66, 0x67, 0x68, 0x69, 0x6A, 0x6B, 0x6C, 0x6D, 0x6E, 0x6F, 0x70, 0x71, 0x72, 0x73, 0x74, 0x75, 0x76, 0x77, 0x78, 0x79, 0x7A, 0x7B, 0x7C, 0x7D, 0x7E, 0x7F -> {}
      case 0x80 -> instruction867(pc);
      case 0x81 -> instruction868(pc);
      case 0x82 -> instruction869(pc);
      case 0x83 -> instruction870(pc);
      case 0x84 -> instruction871(pc);
      case 0x85 -> instruction872(pc);
      case 0x86 -> instruction873(pc);
      case 0x87 -> instruction874(pc);
      case 0x88 -> instruction875(pc);
      case 0x89 -> instruction876(pc);
      case 0x8A -> instruction877(pc);
      case 0x8B -> instruction878(pc);
      case 0x8C -> instruction879(pc);
      case 0x8D -> instruction880(pc);
      case 0x8E -> instruction881(pc);
      case 0x8F -> instruction882(pc);
      case 0x90 -> instruction883(pc);
      case 0x91 -> instruction884(pc);
      case 0x92 -> instruction885(pc);
      case 0x93 -> instruction886(pc);
      case 0x94 -> instruction887(pc);
      case 0x95 -> instruction888(pc);
      case 0x96 -> instruction889(pc);
      case 0x97 -> instruction890(pc);
      case 0x98 -> instruction891(pc);
      case 0x99 -> instruction892(pc);
      case 0x9A -> instruction893(pc);
      case 0x9B -> instruction894(pc);
      case 0x9C -> instruction895(pc);
      case 0x9D -> instruction896(pc);
      case 0x9E -> instruction897(pc);
      case 0x9F -> instruction898(pc);
      case 0xA0 -> instruction899(pc);
      case 0xA1 -> instruction900(pc);
      case 0xA2 -> instruction901(pc);
      case 0xA3 -> instruction902(pc);
      case 0xA4 -> instruction903(pc);
      case 0xA5 -> instruction904(pc);
      case 0xA6 -> instruction905(pc);
      case 0xA7 -> instruction906(pc);
      case 0xA8 -> instruction907(pc);
      case 0xA9 -> instruction908(pc);
      case 0xAA -> instruction909(pc);
      case 0xAB -> instruction910(pc);
      case 0xAC -> instruction911(pc);
      case 0xAD -> instruction912(pc);
      case 0xAE -> instruction913(pc);
      case 0xAF -> instruction914(pc);
      case 0xB0 -> instruction915(pc);
      case 0xB1 -> instruction916(pc);
      case 0xB2 -> instruction917(pc);
      case 0xB3 -> instruction918(pc);
      case 0xB4 -> instruction919(pc);
      case 0xB5 -> instruction920(pc);
      case 0xB6 -> instruction921(pc);
      case 0xB7 -> instruction922(pc);
      case 0xB8 -> instruction923(pc);
      case 0xB9 -> instruction924(pc);
      case 0xBA -> instruction925(pc);
      case 0xBB -> instruction926(pc);
      case 0xBC -> instruction927(pc);
      case 0xBD -> instruction928(pc);
      case 0xBE -> instruction929(pc);
      case 0xBF -> instruction930(pc);
      case 0xC0 -> instruction931(pc);
      case 0xC1 -> instruction932(pc);
      case 0xC2 -> instruction933(pc);
      case 0xC3 -> instruction934(pc);
      case 0xC4 -> instruction935(pc);
      case 0xC5 -> instruction936(pc);
      case 0xC6 -> instruction937(pc);
      case 0xC7 -> instruction938(pc);
      case 0xC8 -> instruction939(pc);
      case 0xC9 -> instruction940(pc);
      case 0xCA -> instruction941(pc);
      case 0xCB -> instruction942(pc);
      case 0xCC -> instruction943(pc);
      case 0xCD -> instruction944(pc);
      case 0xCE -> instruction945(pc);
      case 0xCF -> instruction946(pc);
      case 0xD0 -> instruction947(pc);
      case 0xD1 -> instruction948(pc);
      case 0xD2 -> instruction949(pc);
      case 0xD3 -> instruction950(pc);
      case 0xD4 -> instruction951(pc);
      case 0xD5 -> instruction952(pc);
      case 0xD6 -> instruction953(pc);
      case 0xD7 -> instruction954(pc);
      case 0xD8 -> instruction955(pc);
      case 0xD9 -> instruction956(pc);
      case 0xDA -> instruction957(pc);
      case 0xDB -> instruction958(pc);
      case 0xDC -> instruction959(pc);
      case 0xDD -> instruction960(pc);
      case 0xDE -> instruction961(pc);
      case 0xDF -> instruction962(pc);
      case 0xE0 -> instruction963(pc);
      case 0xE1 -> instruction964(pc);
      case 0xE2 -> instruction965(pc);
      case 0xE3 -> instruction966(pc);
      case 0xE4 -> instruction967(pc);
      case 0xE5 -> instruction968(pc);
      case 0xE6 -> instruction969(pc);
      case 0xE7 -> instruction970(pc);
      case 0xE8 -> instruction971(pc);
      case 0xE9 -> instruction972(pc);
      case 0xEA -> instruction973(pc);
      case 0xEB -> instruction974(pc);
      case 0xEC -> instruction975(pc);
      case 0xED -> instruction976(pc);
      case 0xEE -> instruction977(pc);
      case 0xEF -> instruction978(pc);
      case 0xF0 -> instruction979(pc);
      case 0xF1 -> instruction980(pc);
      case 0xF2 -> instruction981(pc);
      case 0xF3 -> instruction982(pc);
      case 0xF4 -> instruction983(pc);
      case 0xF5 -> instruction984(pc);
      case 0xF6 -> instruction985(pc);
      case 0xF7 -> instruction986(pc);
      case 0xF8 -> instruction987(pc);
      case 0xF9 -> instruction988(pc);
      case 0xFA -> instruction989(pc);
      case 0xFB -> instruction990(pc);
      case 0xFC -> instruction991(pc);
      case 0xFD -> instruction992(pc);
      case 0xFE -> instruction993(pc);
      case 0xFF -> instruction994(pc);
    }
  }

  private void tableFD(int pc, int opcode) {
    switch (opcode) {
      case 0x00, 0x18, 0x20, 0x28, 0x30, 0x31, 0x33, 0x38, 0x3B, 0x40, 0x49, 0x52, 0x5B, 0x64, 0x6D, 0x76, 0x7F, 0xC0, 0xC2, 0xC3, 0xC8, 0xC9, 0xCA, 0xD0, 0xD2, 0xD3, 0xD8, 0xDA, 0xDD, 0xE0, 0xE2, 0xE8, 0xE9, 0xEA, 0xED, 0xF0, 0xF2, 0xF3, 0xF8, 0xF9, 0xFA, 0xFB, 0xFD -> {}
      case 0x01 -> instruction377(pc);
      case 0x02 -> instruction1(pc);
      case 0x03 -> instruction2(pc);
      case 0x04 -> instruction3(pc);
      case 0x05, 0x10 -> instruction4(pc);
      case 0x06 -> instruction378(pc);
      case 0x07 -> instruction6(pc);
      case 0x08 -> instruction7(pc);
      case 0x09 -> instruction725(pc);
      case 0x0A -> instruction9(pc);
      case 0x0B -> instruction10(pc);
      case 0x0C -> instruction11(pc);
      case 0x0D -> instruction12(pc);
      case 0x0E -> instruction380(pc);
      case 0x0F -> instruction14(pc);
      case 0x11 -> instruction381(pc);
      case 0x12 -> instruction16(pc);
      case 0x13 -> instruction17(pc);
      case 0x14 -> instruction18(pc);
      case 0x15 -> instruction19(pc);
      case 0x16 -> instruction382(pc);
      case 0x17 -> instruction21(pc);
      case 0x19 -> instruction726(pc);
      case 0x1A -> instruction23(pc);
      case 0x1B -> instruction24(pc);
      case 0x1C -> instruction25(pc);
      case 0x1D -> instruction26(pc);
      case 0x1E -> instruction384(pc);
      case 0x1F -> instruction28(pc);
      case 0x21 -> instruction727(pc);
      case 0x22 -> instruction728(pc);
      case 0x23 -> instruction729(pc);
      case 0x24 -> instruction730(pc);
      case 0x25 -> instruction731(pc);
      case 0x26 -> instruction732(pc);
      case 0x27 -> instruction35(pc);
      case 0x29 -> instruction733(pc);
      case 0x2A -> instruction734(pc);
      case 0x2B -> instruction735(pc);
      case 0x2C -> instruction736(pc);
      case 0x2D -> instruction737(pc);
      case 0x2E -> instruction738(pc);
      case 0x2F -> instruction42(pc);
      case 0x32 -> instruction397(pc);
      case 0x34 -> instruction739(pc);
      case 0x35 -> instruction740(pc);
      case 0x36 -> instruction741(pc);
      case 0x37 -> instruction47(pc);
      case 0x39 -> instruction742(pc);
      case 0x3A -> instruction402(pc);
      case 0x3C -> instruction50(pc);
      case 0x3D -> instruction51(pc);
      case 0x3E -> instruction403(pc);
      case 0x3F -> instruction53(pc);
      case 0x41 -> instruction54(pc);
      case 0x42 -> instruction55(pc);
      case 0x43 -> instruction56(pc);
      case 0x44 -> instruction743(pc);
      case 0x45 -> instruction744(pc);
      case 0x46 -> instruction745(pc);
      case 0x47 -> instruction60(pc);
      case 0x48 -> instruction61(pc);
      case 0x4A -> instruction62(pc);
      case 0x4B -> instruction63(pc);
      case 0x4C -> instruction746(pc);
      case 0x4D -> instruction747(pc);
      case 0x4E -> instruction748(pc);
      case 0x4F -> instruction67(pc);
      case 0x50 -> instruction68(pc);
      case 0x51 -> instruction69(pc);
      case 0x53 -> instruction70(pc);
      case 0x54 -> instruction749(pc);
      case 0x55 -> instruction750(pc);
      case 0x56 -> instruction751(pc);
      case 0x57 -> instruction74(pc);
      case 0x58 -> instruction75(pc);
      case 0x59 -> instruction76(pc);
      case 0x5A -> instruction77(pc);
      case 0x5C -> instruction752(pc);
      case 0x5D -> instruction753(pc);
      case 0x5E -> instruction754(pc);
      case 0x5F -> instruction81(pc);
      case 0x60 -> instruction755(pc);
      case 0x61 -> instruction756(pc);
      case 0x62 -> instruction757(pc);
      case 0x63 -> instruction758(pc);
      case 0x65 -> instruction759(pc);
      case 0x66 -> instruction760(pc);
      case 0x67 -> instruction761(pc);
      case 0x68 -> instruction762(pc);
      case 0x69 -> instruction763(pc);
      case 0x6A -> instruction764(pc);
      case 0x6B -> instruction765(pc);
      case 0x6C -> instruction766(pc);
      case 0x6E -> instruction767(pc);
      case 0x6F -> instruction768(pc);
      case 0x70 -> instruction769(pc);
      case 0x71 -> instruction770(pc);
      case 0x72 -> instruction771(pc);
      case 0x73 -> instruction772(pc);
      case 0x74 -> instruction773(pc);
      case 0x75 -> instruction774(pc);
      case 0x77 -> instruction775(pc);
      case 0x78 -> instruction103(pc);
      case 0x79 -> instruction104(pc);
      case 0x7A -> instruction105(pc);
      case 0x7B -> instruction106(pc);
      case 0x7C -> instruction776(pc);
      case 0x7D -> instruction777(pc);
      case 0x7E -> instruction778(pc);
      case 0x80 -> instruction110(pc);
      case 0x81 -> instruction111(pc);
      case 0x82 -> instruction112(pc);
      case 0x83 -> instruction113(pc);
      case 0x84 -> instruction779(pc);
      case 0x85 -> instruction780(pc);
      case 0x86 -> instruction781(pc);
      case 0x87 -> instruction117(pc);
      case 0x88 -> instruction118(pc);
      case 0x89 -> instruction119(pc);
      case 0x8A -> instruction120(pc);
      case 0x8B -> instruction121(pc);
      case 0x8C -> instruction782(pc);
      case 0x8D -> instruction783(pc);
      case 0x8E -> instruction784(pc);
      case 0x8F -> instruction125(pc);
      case 0x90 -> instruction126(pc);
      case 0x91 -> instruction127(pc);
      case 0x92 -> instruction128(pc);
      case 0x93 -> instruction129(pc);
      case 0x94 -> instruction785(pc);
      case 0x95 -> instruction786(pc);
      case 0x96 -> instruction787(pc);
      case 0x97 -> instruction133(pc);
      case 0x98 -> instruction134(pc);
      case 0x99 -> instruction135(pc);
      case 0x9A -> instruction136(pc);
      case 0x9B -> instruction137(pc);
      case 0x9C -> instruction788(pc);
      case 0x9D -> instruction789(pc);
      case 0x9E -> instruction790(pc);
      case 0x9F -> instruction141(pc);
      case 0xA0 -> instruction142(pc);
      case 0xA1 -> instruction143(pc);
      case 0xA2 -> instruction144(pc);
      case 0xA3 -> instruction145(pc);
      case 0xA4 -> instruction791(pc);
      case 0xA5 -> instruction792(pc);
      case 0xA6 -> instruction793(pc);
      case 0xA7 -> instruction149(pc);
      case 0xA8 -> instruction150(pc);
      case 0xA9 -> instruction151(pc);
      case 0xAA -> instruction152(pc);
      case 0xAB -> instruction153(pc);
      case 0xAC -> instruction794(pc);
      case 0xAD -> instruction795(pc);
      case 0xAE -> instruction796(pc);
      case 0xAF -> instruction157(pc);
      case 0xB0 -> instruction158(pc);
      case 0xB1 -> instruction159(pc);
      case 0xB2 -> instruction160(pc);
      case 0xB3 -> instruction161(pc);
      case 0xB4 -> instruction797(pc);
      case 0xB5 -> instruction798(pc);
      case 0xB6 -> instruction799(pc);
      case 0xB7 -> instruction165(pc);
      case 0xB8 -> instruction166(pc);
      case 0xB9 -> instruction167(pc);
      case 0xBA -> instruction168(pc);
      case 0xBB -> instruction169(pc);
      case 0xBC -> instruction800(pc);
      case 0xBD -> instruction801(pc);
      case 0xBE -> instruction802(pc);
      case 0xBF -> instruction173(pc);
      case 0xC1 -> instruction174(pc);
      case 0xC4 -> instruction464(pc);
      case 0xC5 -> instruction176(pc);
      case 0xC6 -> instruction465(pc);
      case 0xC7, 0xCF, 0xD7, 0xDF, 0xE7, 0xEF, 0xF7, 0xFF -> instruction178(pc);
      case 0xCB -> tableFDCB(pc, peek(pc + 3));
      case 0xCC -> instruction658(pc);
      case 0xCD -> instruction659(pc);
      case 0xCE -> instruction660(pc);
      case 0xD1 -> instruction370(pc);
      case 0xD4 -> instruction661(pc);
      case 0xD5 -> instruction372(pc);
      case 0xD6 -> instruction662(pc);
      case 0xD9 -> instruction374(pc);
      case 0xDB -> instruction375(pc);
      case 0xDC -> instruction663(pc);
      case 0xDE -> instruction664(pc);
      case 0xE1 -> instruction995(pc);
      case 0xE3 -> instruction996(pc);
      case 0xE4 -> instruction667(pc);
      case 0xE5 -> instruction997(pc);
      case 0xE6 -> instruction669(pc);
      case 0xEB -> instruction670(pc);
      case 0xEC -> instruction671(pc);
      case 0xEE -> instruction672(pc);
      case 0xF1 -> instruction673(pc);
      case 0xF4 -> instruction674(pc);
      case 0xF5 -> instruction675(pc);
      case 0xF6 -> instruction676(pc);
      case 0xFC -> instruction677(pc);
      case 0xFE -> instruction678(pc);
    }
  }

  private void table(int pc, int opcode) {
    switch (opcode) {
      case 0x00, 0x18, 0x20, 0x28, 0x30, 0x31, 0x33, 0x38, 0x3B, 0x40, 0x49, 0x52, 0x5B, 0x64, 0x6D, 0x76, 0x7F, 0xC0, 0xC2, 0xC3, 0xC8, 0xC9, 0xCA, 0xD0, 0xD2, 0xD3, 0xD8, 0xDA, 0xE0, 0xE2, 0xE8, 0xE9, 0xEA, 0xF0, 0xF2, 0xF3, 0xF8, 0xF9, 0xFA, 0xFB -> {}
      case 0x01 -> instruction0(pc);
      case 0x02 -> instruction1(pc);
      case 0x03 -> instruction2(pc);
      case 0x04 -> instruction3(pc);
      case 0x05, 0x10 -> instruction4(pc);
      case 0x06 -> instruction5(pc);
      case 0x07 -> instruction6(pc);
      case 0x08 -> instruction7(pc);
      case 0x09 -> instruction8(pc);
      case 0x0A -> instruction9(pc);
      case 0x0B -> instruction10(pc);
      case 0x0C -> instruction11(pc);
      case 0x0D -> instruction12(pc);
      case 0x0E -> instruction13(pc);
      case 0x0F -> instruction14(pc);
      case 0x11 -> instruction15(pc);
      case 0x12 -> instruction16(pc);
      case 0x13 -> instruction17(pc);
      case 0x14 -> instruction18(pc);
      case 0x15 -> instruction19(pc);
      case 0x16 -> instruction20(pc);
      case 0x17 -> instruction21(pc);
      case 0x19 -> instruction22(pc);
      case 0x1A -> instruction23(pc);
      case 0x1B -> instruction24(pc);
      case 0x1C -> instruction25(pc);
      case 0x1D -> instruction26(pc);
      case 0x1E -> instruction27(pc);
      case 0x1F -> instruction28(pc);
      case 0x21 -> instruction29(pc);
      case 0x22 -> instruction30(pc);
      case 0x23 -> instruction31(pc);
      case 0x24 -> instruction32(pc);
      case 0x25 -> instruction33(pc);
      case 0x26 -> instruction34(pc);
      case 0x27 -> instruction35(pc);
      case 0x29 -> instruction36(pc);
      case 0x2A -> instruction37(pc);
      case 0x2B -> instruction38(pc);
      case 0x2C -> instruction39(pc);
      case 0x2D -> instruction40(pc);
      case 0x2E -> instruction41(pc);
      case 0x2F -> instruction42(pc);
      case 0x32 -> instruction43(pc);
      case 0x34 -> instruction44(pc);
      case 0x35 -> instruction45(pc);
      case 0x36 -> instruction46(pc);
      case 0x37 -> instruction47(pc);
      case 0x39 -> instruction48(pc);
      case 0x3A -> instruction49(pc);
      case 0x3C -> instruction50(pc);
      case 0x3D -> instruction51(pc);
      case 0x3E -> instruction52(pc);
      case 0x3F -> instruction53(pc);
      case 0x41 -> instruction54(pc);
      case 0x42 -> instruction55(pc);
      case 0x43 -> instruction56(pc);
      case 0x44 -> instruction57(pc);
      case 0x45 -> instruction58(pc);
      case 0x46 -> instruction59(pc);
      case 0x47 -> instruction60(pc);
      case 0x48 -> instruction61(pc);
      case 0x4A -> instruction62(pc);
      case 0x4B -> instruction63(pc);
      case 0x4C -> instruction64(pc);
      case 0x4D -> instruction65(pc);
      case 0x4E -> instruction66(pc);
      case 0x4F -> instruction67(pc);
      case 0x50 -> instruction68(pc);
      case 0x51 -> instruction69(pc);
      case 0x53 -> instruction70(pc);
      case 0x54 -> instruction71(pc);
      case 0x55 -> instruction72(pc);
      case 0x56 -> instruction73(pc);
      case 0x57 -> instruction74(pc);
      case 0x58 -> instruction75(pc);
      case 0x59 -> instruction76(pc);
      case 0x5A -> instruction77(pc);
      case 0x5C -> instruction78(pc);
      case 0x5D -> instruction79(pc);
      case 0x5E -> instruction80(pc);
      case 0x5F -> instruction81(pc);
      case 0x60 -> instruction82(pc);
      case 0x61 -> instruction83(pc);
      case 0x62 -> instruction84(pc);
      case 0x63 -> instruction85(pc);
      case 0x65 -> instruction86(pc);
      case 0x66 -> instruction87(pc);
      case 0x67 -> instruction88(pc);
      case 0x68 -> instruction89(pc);
      case 0x69 -> instruction90(pc);
      case 0x6A -> instruction91(pc);
      case 0x6B -> instruction92(pc);
      case 0x6C -> instruction93(pc);
      case 0x6E -> instruction94(pc);
      case 0x6F -> instruction95(pc);
      case 0x70 -> instruction96(pc);
      case 0x71 -> instruction97(pc);
      case 0x72 -> instruction98(pc);
      case 0x73 -> instruction99(pc);
      case 0x74 -> instruction100(pc);
      case 0x75 -> instruction101(pc);
      case 0x77 -> instruction102(pc);
      case 0x78 -> instruction103(pc);
      case 0x79 -> instruction104(pc);
      case 0x7A -> instruction105(pc);
      case 0x7B -> instruction106(pc);
      case 0x7C -> instruction107(pc);
      case 0x7D -> instruction108(pc);
      case 0x7E -> instruction109(pc);
      case 0x80 -> instruction110(pc);
      case 0x81 -> instruction111(pc);
      case 0x82 -> instruction112(pc);
      case 0x83 -> instruction113(pc);
      case 0x84 -> instruction114(pc);
      case 0x85 -> instruction115(pc);
      case 0x86 -> instruction116(pc);
      case 0x87 -> instruction117(pc);
      case 0x88 -> instruction118(pc);
      case 0x89 -> instruction119(pc);
      case 0x8A -> instruction120(pc);
      case 0x8B -> instruction121(pc);
      case 0x8C -> instruction122(pc);
      case 0x8D -> instruction123(pc);
      case 0x8E -> instruction124(pc);
      case 0x8F -> instruction125(pc);
      case 0x90 -> instruction126(pc);
      case 0x91 -> instruction127(pc);
      case 0x92 -> instruction128(pc);
      case 0x93 -> instruction129(pc);
      case 0x94 -> instruction130(pc);
      case 0x95 -> instruction131(pc);
      case 0x96 -> instruction132(pc);
      case 0x97 -> instruction133(pc);
      case 0x98 -> instruction134(pc);
      case 0x99 -> instruction135(pc);
      case 0x9A -> instruction136(pc);
      case 0x9B -> instruction137(pc);
      case 0x9C -> instruction138(pc);
      case 0x9D -> instruction139(pc);
      case 0x9E -> instruction140(pc);
      case 0x9F -> instruction141(pc);
      case 0xA0 -> instruction142(pc);
      case 0xA1 -> instruction143(pc);
      case 0xA2 -> instruction144(pc);
      case 0xA3 -> instruction145(pc);
      case 0xA4 -> instruction146(pc);
      case 0xA5 -> instruction147(pc);
      case 0xA6 -> instruction148(pc);
      case 0xA7 -> instruction149(pc);
      case 0xA8 -> instruction150(pc);
      case 0xA9 -> instruction151(pc);
      case 0xAA -> instruction152(pc);
      case 0xAB -> instruction153(pc);
      case 0xAC -> instruction154(pc);
      case 0xAD -> instruction155(pc);
      case 0xAE -> instruction156(pc);
      case 0xAF -> instruction157(pc);
      case 0xB0 -> instruction158(pc);
      case 0xB1 -> instruction159(pc);
      case 0xB2 -> instruction160(pc);
      case 0xB3 -> instruction161(pc);
      case 0xB4 -> instruction162(pc);
      case 0xB5 -> instruction163(pc);
      case 0xB6 -> instruction164(pc);
      case 0xB7 -> instruction165(pc);
      case 0xB8 -> instruction166(pc);
      case 0xB9 -> instruction167(pc);
      case 0xBA -> instruction168(pc);
      case 0xBB -> instruction169(pc);
      case 0xBC -> instruction170(pc);
      case 0xBD -> instruction171(pc);
      case 0xBE -> instruction172(pc);
      case 0xBF -> instruction173(pc);
      case 0xC1 -> instruction174(pc);
      case 0xC4 -> instruction175(pc);
      case 0xC5 -> instruction176(pc);
      case 0xC6 -> instruction177(pc);
      case 0xC7, 0xCF, 0xD7, 0xDF, 0xE7, 0xEF, 0xF7, 0xFF -> instruction178(pc);
      case 0xCB -> tableCB(pc, peek(pc + 1));
      case 0xCC -> instruction367(pc);
      case 0xCD -> instruction368(pc);
      case 0xCE -> instruction369(pc);
      case 0xD1 -> instruction370(pc);
      case 0xD4 -> instruction371(pc);
      case 0xD5 -> instruction372(pc);
      case 0xD6 -> instruction373(pc);
      case 0xD9 -> instruction374(pc);
      case 0xDB -> instruction375(pc);
      case 0xDC -> instruction376(pc);
      case 0xDD -> tableDD(pc, peek(pc + 1));
      case 0xDE -> instruction679(pc);
      case 0xE1 -> instruction680(pc);
      case 0xE3 -> instruction681(pc);
      case 0xE4 -> instruction682(pc);
      case 0xE5 -> instruction683(pc);
      case 0xE6 -> instruction684(pc);
      case 0xEB -> instruction670(pc);
      case 0xEC -> instruction685(pc);
      case 0xED -> tableED(pc, peek(pc + 1));
      case 0xEE -> instruction721(pc);
      case 0xF1 -> instruction673(pc);
      case 0xF4 -> instruction722(pc);
      case 0xF5 -> instruction675(pc);
      case 0xF6 -> instruction723(pc);
      case 0xFC -> instruction724(pc);
      case 0xFD -> tableFD(pc, peek(pc + 1));
      case 0xFE -> instruction998(pc);
    }
  }

  private void instruction0(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    long v3 = w1;
    long v4 = w0;
    b = v3;
    c = v4;
  }

  private void instruction1(int pc) {
    int at0;
    if (b == inEveryPlane((int) b) && c == inEveryPlane((int) c)) {
      int v1 = ((((int) b & 0xFF) << 8) | ((int) c & 0xFF));
      at0 = (((v1 == bc()) || alignment.takesTheMachines(bc())) ? bc() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(bc());
      at0 = at((v2 ? inEveryPlane((bc() >> 8)) : b), (v2 ? inEveryPlane((bc() & 0xFF)) : c));
    }
    store(at0, a, -1L);
  }

  private void instruction2(int pc) {
    int v0 = (((((int) b & 0xFF) << 8) | ((int) c & 0xFF)) + 1);
    int v1 = (((((int) (b >>> 8) & 0xFF) << 8) | ((int) (c >>> 8) & 0xFF)) + 1);
    int v2 = (((((int) (b >>> 16) & 0xFF) << 8) | ((int) (c >>> 16) & 0xFF)) + 1);
    int v3 = (((((int) (b >>> 24) & 0xFF) << 8) | ((int) (c >>> 24) & 0xFF)) + 1);
    int v4 = (((((int) (b >>> 32) & 0xFF) << 8) | ((int) (c >>> 32) & 0xFF)) + 1);
    int v5 = (((((int) (b >>> 40) & 0xFF) << 8) | ((int) (c >>> 40) & 0xFF)) + 1);
    int v6 = (((((int) (b >>> 48) & 0xFF) << 8) | ((int) (c >>> 48) & 0xFF)) + 1);
    int v7 = (((((int) (b >>> 56) & 0xFF) << 8) | ((int) (c >>> 56) & 0xFF)) + 1);
    long v8 = (long) (((v0 >> 8) & 0xFF))
        | (long) (((v1 >> 8) & 0xFF)) << 8
        | (long) (((v2 >> 8) & 0xFF)) << 16
        | (long) (((v3 >> 8) & 0xFF)) << 24
        | (long) (((v4 >> 8) & 0xFF)) << 32
        | (long) (((v5 >> 8) & 0xFF)) << 40
        | (long) (((v6 >> 8) & 0xFF)) << 48
        | (long) (((v7 >> 8) & 0xFF)) << 56;
    long v9 = v8;
    long v10 = add(EVERY_PLANE, c, 0L);
    long v11 = v10;
    b = v9;
    c = v11;
  }

  private void instruction3(int pc) {
    long v0 = add(EVERY_PLANE, b, 0L);
    long v1 = v0;
    b = v1;
  }

  private void instruction4(int pc) {
    long v0 = sub(b, EVERY_PLANE, 0L);
    long v1 = v0;
    b = v1;
  }

  private void instruction5(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    long w0 = load(v0);
    long v1 = w0;
    b = v1;
  }

  private void instruction6(int pc) {
    long v0 = borrows(a, a, a);
    long v1 = add(a, a, v0);
    long v2 = v1;
    long v3 = borrows(v1, a, v1);
    long v4 = v3;
    a = v2;
    carry = v4;
  }

  private void instruction7(int pc) {
    long v0 = ax;
    long v1 = carryx;
    long v2 = (a | inEveryPlane((machineF() >> 8)));
    long v3 = carry;
    a = v0;
    carry = v1;
    ax = v2;
    carryx = v3;
  }

  private void instruction8(int pc) {
    int v0 = (((int) h & 0xFF) << 8);
    int v1 = ((v0 | ((int) l & 0xFF)) + ((((int) b & 0xFF) << 8) | ((int) c & 0xFF)));
    int v2 = (((int) (h >>> 8) & 0xFF) << 8);
    int v3 = ((v2 | ((int) (l >>> 8) & 0xFF)) + ((((int) (b >>> 8) & 0xFF) << 8) | ((int) (c >>> 8) & 0xFF)));
    int v4 = (((int) (h >>> 16) & 0xFF) << 8);
    int v5 = ((v4 | ((int) (l >>> 16) & 0xFF)) + ((((int) (b >>> 16) & 0xFF) << 8) | ((int) (c >>> 16) & 0xFF)));
    int v6 = (((int) (h >>> 24) & 0xFF) << 8);
    int v7 = ((v6 | ((int) (l >>> 24) & 0xFF)) + ((((int) (b >>> 24) & 0xFF) << 8) | ((int) (c >>> 24) & 0xFF)));
    int v8 = (((int) (h >>> 32) & 0xFF) << 8);
    int v9 = ((v8 | ((int) (l >>> 32) & 0xFF)) + ((((int) (b >>> 32) & 0xFF) << 8) | ((int) (c >>> 32) & 0xFF)));
    int v10 = (((int) (h >>> 40) & 0xFF) << 8);
    int v11 = ((v10 | ((int) (l >>> 40) & 0xFF)) + ((((int) (b >>> 40) & 0xFF) << 8) | ((int) (c >>> 40) & 0xFF)));
    int v12 = (((int) (h >>> 48) & 0xFF) << 8);
    int v13 = ((v12 | ((int) (l >>> 48) & 0xFF)) + ((((int) (b >>> 48) & 0xFF) << 8) | ((int) (c >>> 48) & 0xFF)));
    int v14 = (((int) (h >>> 56) & 0xFF) << 8);
    int v15 = ((v14 | ((int) (l >>> 56) & 0xFF)) + ((((int) (b >>> 56) & 0xFF) << 8) | ((int) (c >>> 56) & 0xFF)));
    long v16 = (long) ((((((((v0 & 0x800) >> 4) | (v1 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0))
        | (long) ((((((((v2 & 0x800) >> 4) | (v3 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 8
        | (long) ((((((((v4 & 0x800) >> 4) | (v5 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 16
        | (long) ((((((((v6 & 0x800) >> 4) | (v7 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 24
        | (long) ((((((((v8 & 0x800) >> 4) | (v9 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 32
        | (long) ((((((((v10 & 0x800) >> 4) | (v11 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 40
        | (long) ((((((((v12 & 0x800) >> 4) | (v13 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 48
        | (long) ((((((((v14 & 0x800) >> 4) | (v15 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 56;
    long v17 = v16;
    long v18 = (long) (((v1 >> 8) & 0xFF))
        | (long) (((v3 >> 8) & 0xFF)) << 8
        | (long) (((v5 >> 8) & 0xFF)) << 16
        | (long) (((v7 >> 8) & 0xFF)) << 24
        | (long) (((v9 >> 8) & 0xFF)) << 32
        | (long) (((v11 >> 8) & 0xFF)) << 40
        | (long) (((v13 >> 8) & 0xFF)) << 48
        | (long) (((v15 >> 8) & 0xFF)) << 56;
    long v19 = v18;
    long v20 = (long) ((v1 & 0xFF))
        | (long) ((v3 & 0xFF)) << 8
        | (long) ((v5 & 0xFF)) << 16
        | (long) ((v7 & 0xFF)) << 24
        | (long) ((v9 & 0xFF)) << 32
        | (long) ((v11 & 0xFF)) << 40
        | (long) ((v13 & 0xFF)) << 48
        | (long) ((v15 & 0xFF)) << 56;
    long v21 = v20;
    carry = v17;
    h = v19;
    l = v21;
  }

  private void instruction9(int pc) {
    int at0;
    if (b == inEveryPlane((int) b) && c == inEveryPlane((int) c)) {
      int v1 = ((((int) b & 0xFF) << 8) | ((int) c & 0xFF));
      at0 = (((v1 == bc()) || alignment.takesTheMachines(bc())) ? bc() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(bc());
      at0 = at((v2 ? inEveryPlane((bc() >> 8)) : b), (v2 ? inEveryPlane((bc() & 0xFF)) : c));
    }
    long w0 = load(at0);
    long v3 = w0;
    a = v3;
  }

  private void instruction10(int pc) {
    int v0 = (((((int) b & 0xFF) << 8) | ((int) c & 0xFF)) - 1);
    int v1 = (((((int) (b >>> 8) & 0xFF) << 8) | ((int) (c >>> 8) & 0xFF)) - 1);
    int v2 = (((((int) (b >>> 16) & 0xFF) << 8) | ((int) (c >>> 16) & 0xFF)) - 1);
    int v3 = (((((int) (b >>> 24) & 0xFF) << 8) | ((int) (c >>> 24) & 0xFF)) - 1);
    int v4 = (((((int) (b >>> 32) & 0xFF) << 8) | ((int) (c >>> 32) & 0xFF)) - 1);
    int v5 = (((((int) (b >>> 40) & 0xFF) << 8) | ((int) (c >>> 40) & 0xFF)) - 1);
    int v6 = (((((int) (b >>> 48) & 0xFF) << 8) | ((int) (c >>> 48) & 0xFF)) - 1);
    int v7 = (((((int) (b >>> 56) & 0xFF) << 8) | ((int) (c >>> 56) & 0xFF)) - 1);
    long v8 = (long) (((v0 >> 8) & 0xFF))
        | (long) (((v1 >> 8) & 0xFF)) << 8
        | (long) (((v2 >> 8) & 0xFF)) << 16
        | (long) (((v3 >> 8) & 0xFF)) << 24
        | (long) (((v4 >> 8) & 0xFF)) << 32
        | (long) (((v5 >> 8) & 0xFF)) << 40
        | (long) (((v6 >> 8) & 0xFF)) << 48
        | (long) (((v7 >> 8) & 0xFF)) << 56;
    long v9 = v8;
    long v10 = sub(c, EVERY_PLANE, 0L);
    long v11 = v10;
    b = v9;
    c = v11;
  }

  private void instruction11(int pc) {
    long v0 = add(EVERY_PLANE, c, 0L);
    long v1 = v0;
    c = v1;
  }

  private void instruction12(int pc) {
    long v0 = sub(c, EVERY_PLANE, 0L);
    long v1 = v0;
    c = v1;
  }

  private void instruction13(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    long w0 = load(v0);
    long v1 = w0;
    c = v1;
  }

  private void instruction14(int pc) {
    long v0 = bottom(a);
    long v1 = shiftedRight(a, v0);
    long v2 = v1;
    long v3 = (a & inEveryPlane(1));
    a = v2;
    carry = v3;
  }

  private void instruction15(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    long v3 = w1;
    long v4 = w0;
    d = v3;
    e = v4;
  }

  private void instruction16(int pc) {
    int at0;
    if (d == inEveryPlane((int) d) && e == inEveryPlane((int) e)) {
      int v1 = ((((int) d & 0xFF) << 8) | ((int) e & 0xFF));
      at0 = (((v1 == de()) || alignment.takesTheMachines(de())) ? de() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(de());
      at0 = at((v2 ? inEveryPlane((de() >> 8)) : d), (v2 ? inEveryPlane((de() & 0xFF)) : e));
    }
    store(at0, a, -1L);
  }

  private void instruction17(int pc) {
    int v0 = (((((int) d & 0xFF) << 8) | ((int) e & 0xFF)) + 1);
    int v1 = (((((int) (d >>> 8) & 0xFF) << 8) | ((int) (e >>> 8) & 0xFF)) + 1);
    int v2 = (((((int) (d >>> 16) & 0xFF) << 8) | ((int) (e >>> 16) & 0xFF)) + 1);
    int v3 = (((((int) (d >>> 24) & 0xFF) << 8) | ((int) (e >>> 24) & 0xFF)) + 1);
    int v4 = (((((int) (d >>> 32) & 0xFF) << 8) | ((int) (e >>> 32) & 0xFF)) + 1);
    int v5 = (((((int) (d >>> 40) & 0xFF) << 8) | ((int) (e >>> 40) & 0xFF)) + 1);
    int v6 = (((((int) (d >>> 48) & 0xFF) << 8) | ((int) (e >>> 48) & 0xFF)) + 1);
    int v7 = (((((int) (d >>> 56) & 0xFF) << 8) | ((int) (e >>> 56) & 0xFF)) + 1);
    long v8 = (long) (((v0 >> 8) & 0xFF))
        | (long) (((v1 >> 8) & 0xFF)) << 8
        | (long) (((v2 >> 8) & 0xFF)) << 16
        | (long) (((v3 >> 8) & 0xFF)) << 24
        | (long) (((v4 >> 8) & 0xFF)) << 32
        | (long) (((v5 >> 8) & 0xFF)) << 40
        | (long) (((v6 >> 8) & 0xFF)) << 48
        | (long) (((v7 >> 8) & 0xFF)) << 56;
    long v9 = v8;
    long v10 = add(EVERY_PLANE, e, 0L);
    long v11 = v10;
    d = v9;
    e = v11;
  }

  private void instruction18(int pc) {
    long v0 = add(EVERY_PLANE, d, 0L);
    long v1 = v0;
    d = v1;
  }

  private void instruction19(int pc) {
    long v0 = sub(d, EVERY_PLANE, 0L);
    long v1 = v0;
    d = v1;
  }

  private void instruction20(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    long w0 = load(v0);
    long v1 = w0;
    d = v1;
  }

  private void instruction21(int pc) {
    long v0 = add(a, a, carry);
    long v1 = v0;
    long v2 = borrows(a, a, a);
    long v3 = add(a, a, v2);
    long v4 = borrows(v3, a, v3);
    long v5 = v4;
    a = v1;
    carry = v5;
  }

  private void instruction22(int pc) {
    int v0 = (((int) h & 0xFF) << 8);
    int v1 = ((v0 | ((int) l & 0xFF)) + ((((int) d & 0xFF) << 8) | ((int) e & 0xFF)));
    int v2 = (((int) (h >>> 8) & 0xFF) << 8);
    int v3 = ((v2 | ((int) (l >>> 8) & 0xFF)) + ((((int) (d >>> 8) & 0xFF) << 8) | ((int) (e >>> 8) & 0xFF)));
    int v4 = (((int) (h >>> 16) & 0xFF) << 8);
    int v5 = ((v4 | ((int) (l >>> 16) & 0xFF)) + ((((int) (d >>> 16) & 0xFF) << 8) | ((int) (e >>> 16) & 0xFF)));
    int v6 = (((int) (h >>> 24) & 0xFF) << 8);
    int v7 = ((v6 | ((int) (l >>> 24) & 0xFF)) + ((((int) (d >>> 24) & 0xFF) << 8) | ((int) (e >>> 24) & 0xFF)));
    int v8 = (((int) (h >>> 32) & 0xFF) << 8);
    int v9 = ((v8 | ((int) (l >>> 32) & 0xFF)) + ((((int) (d >>> 32) & 0xFF) << 8) | ((int) (e >>> 32) & 0xFF)));
    int v10 = (((int) (h >>> 40) & 0xFF) << 8);
    int v11 = ((v10 | ((int) (l >>> 40) & 0xFF)) + ((((int) (d >>> 40) & 0xFF) << 8) | ((int) (e >>> 40) & 0xFF)));
    int v12 = (((int) (h >>> 48) & 0xFF) << 8);
    int v13 = ((v12 | ((int) (l >>> 48) & 0xFF)) + ((((int) (d >>> 48) & 0xFF) << 8) | ((int) (e >>> 48) & 0xFF)));
    int v14 = (((int) (h >>> 56) & 0xFF) << 8);
    int v15 = ((v14 | ((int) (l >>> 56) & 0xFF)) + ((((int) (d >>> 56) & 0xFF) << 8) | ((int) (e >>> 56) & 0xFF)));
    long v16 = (long) ((((((((v0 & 0x800) >> 4) | (v1 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0))
        | (long) ((((((((v2 & 0x800) >> 4) | (v3 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 8
        | (long) ((((((((v4 & 0x800) >> 4) | (v5 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 16
        | (long) ((((((((v6 & 0x800) >> 4) | (v7 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 24
        | (long) ((((((((v8 & 0x800) >> 4) | (v9 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 32
        | (long) ((((((((v10 & 0x800) >> 4) | (v11 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 40
        | (long) ((((((((v12 & 0x800) >> 4) | (v13 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 48
        | (long) ((((((((v14 & 0x800) >> 4) | (v15 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 56;
    long v17 = v16;
    long v18 = (long) (((v1 >> 8) & 0xFF))
        | (long) (((v3 >> 8) & 0xFF)) << 8
        | (long) (((v5 >> 8) & 0xFF)) << 16
        | (long) (((v7 >> 8) & 0xFF)) << 24
        | (long) (((v9 >> 8) & 0xFF)) << 32
        | (long) (((v11 >> 8) & 0xFF)) << 40
        | (long) (((v13 >> 8) & 0xFF)) << 48
        | (long) (((v15 >> 8) & 0xFF)) << 56;
    long v19 = v18;
    long v20 = (long) ((v1 & 0xFF))
        | (long) ((v3 & 0xFF)) << 8
        | (long) ((v5 & 0xFF)) << 16
        | (long) ((v7 & 0xFF)) << 24
        | (long) ((v9 & 0xFF)) << 32
        | (long) ((v11 & 0xFF)) << 40
        | (long) ((v13 & 0xFF)) << 48
        | (long) ((v15 & 0xFF)) << 56;
    long v21 = v20;
    carry = v17;
    h = v19;
    l = v21;
  }

  private void instruction23(int pc) {
    int at0;
    if (d == inEveryPlane((int) d) && e == inEveryPlane((int) e)) {
      int v1 = ((((int) d & 0xFF) << 8) | ((int) e & 0xFF));
      at0 = (((v1 == de()) || alignment.takesTheMachines(de())) ? de() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(de());
      at0 = at((v2 ? inEveryPlane((de() >> 8)) : d), (v2 ? inEveryPlane((de() & 0xFF)) : e));
    }
    long w0 = load(at0);
    long v3 = w0;
    a = v3;
  }

  private void instruction24(int pc) {
    int v0 = (((((int) d & 0xFF) << 8) | ((int) e & 0xFF)) - 1);
    int v1 = (((((int) (d >>> 8) & 0xFF) << 8) | ((int) (e >>> 8) & 0xFF)) - 1);
    int v2 = (((((int) (d >>> 16) & 0xFF) << 8) | ((int) (e >>> 16) & 0xFF)) - 1);
    int v3 = (((((int) (d >>> 24) & 0xFF) << 8) | ((int) (e >>> 24) & 0xFF)) - 1);
    int v4 = (((((int) (d >>> 32) & 0xFF) << 8) | ((int) (e >>> 32) & 0xFF)) - 1);
    int v5 = (((((int) (d >>> 40) & 0xFF) << 8) | ((int) (e >>> 40) & 0xFF)) - 1);
    int v6 = (((((int) (d >>> 48) & 0xFF) << 8) | ((int) (e >>> 48) & 0xFF)) - 1);
    int v7 = (((((int) (d >>> 56) & 0xFF) << 8) | ((int) (e >>> 56) & 0xFF)) - 1);
    long v8 = (long) (((v0 >> 8) & 0xFF))
        | (long) (((v1 >> 8) & 0xFF)) << 8
        | (long) (((v2 >> 8) & 0xFF)) << 16
        | (long) (((v3 >> 8) & 0xFF)) << 24
        | (long) (((v4 >> 8) & 0xFF)) << 32
        | (long) (((v5 >> 8) & 0xFF)) << 40
        | (long) (((v6 >> 8) & 0xFF)) << 48
        | (long) (((v7 >> 8) & 0xFF)) << 56;
    long v9 = v8;
    long v10 = sub(e, EVERY_PLANE, 0L);
    long v11 = v10;
    d = v9;
    e = v11;
  }

  private void instruction25(int pc) {
    long v0 = add(EVERY_PLANE, e, 0L);
    long v1 = v0;
    e = v1;
  }

  private void instruction26(int pc) {
    long v0 = sub(e, EVERY_PLANE, 0L);
    long v1 = v0;
    e = v1;
  }

  private void instruction27(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    long w0 = load(v0);
    long v1 = w0;
    e = v1;
  }

  private void instruction28(int pc) {
    long v0 = shiftedRight(a, carry);
    long v1 = v0;
    long v2 = (a & inEveryPlane(1));
    a = v1;
    carry = v2;
  }

  private void instruction29(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    long v3 = w1;
    long v4 = w0;
    h = v3;
    l = v4;
  }

  private void instruction30(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v4 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
      at3 = v4;
    } else {
      at3 = at(w1, w0);
    }
    store(at3, l, -1L);
    int at5;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v6 = ((int) w1 & 0xFF);
      int v7 = ((int) w0 & 0xFF);
      int v8 = ((v6 << 8) | v7);
      at5 = ((v8 + 1) & 0xFFFF);
    } else {
      int v9 = pc;
      int v10 = v9;
      long high11 = 0, low11 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v12 = ((int) (w1 >>> k) & 0xFF);
        int v13 = ((int) (w0 >>> k) & 0xFF);
        int v14 = ((v12 << 8) | v13);
        int v15 = ((v14 + 1) & 0xFFFF);
        high11 |= (long) (v15 >> 8 & 0xFF) << k;
        low11 |= (long) (v15 & 0xFF) << k;
      }
      at5 = at(high11, low11);
    }
    store(at5, h, -1L);
  }

  private void instruction31(int pc) {
    int v0 = (((((int) h & 0xFF) << 8) | ((int) l & 0xFF)) + 1);
    int v1 = (((((int) (h >>> 8) & 0xFF) << 8) | ((int) (l >>> 8) & 0xFF)) + 1);
    int v2 = (((((int) (h >>> 16) & 0xFF) << 8) | ((int) (l >>> 16) & 0xFF)) + 1);
    int v3 = (((((int) (h >>> 24) & 0xFF) << 8) | ((int) (l >>> 24) & 0xFF)) + 1);
    int v4 = (((((int) (h >>> 32) & 0xFF) << 8) | ((int) (l >>> 32) & 0xFF)) + 1);
    int v5 = (((((int) (h >>> 40) & 0xFF) << 8) | ((int) (l >>> 40) & 0xFF)) + 1);
    int v6 = (((((int) (h >>> 48) & 0xFF) << 8) | ((int) (l >>> 48) & 0xFF)) + 1);
    int v7 = (((((int) (h >>> 56) & 0xFF) << 8) | ((int) (l >>> 56) & 0xFF)) + 1);
    long v8 = (long) (((v0 >> 8) & 0xFF))
        | (long) (((v1 >> 8) & 0xFF)) << 8
        | (long) (((v2 >> 8) & 0xFF)) << 16
        | (long) (((v3 >> 8) & 0xFF)) << 24
        | (long) (((v4 >> 8) & 0xFF)) << 32
        | (long) (((v5 >> 8) & 0xFF)) << 40
        | (long) (((v6 >> 8) & 0xFF)) << 48
        | (long) (((v7 >> 8) & 0xFF)) << 56;
    long v9 = v8;
    long v10 = add(EVERY_PLANE, l, 0L);
    long v11 = v10;
    h = v9;
    l = v11;
  }

  private void instruction32(int pc) {
    long v0 = add(EVERY_PLANE, h, 0L);
    long v1 = v0;
    h = v1;
  }

  private void instruction33(int pc) {
    long v0 = sub(h, EVERY_PLANE, 0L);
    long v1 = v0;
    h = v1;
  }

  private void instruction34(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    long w0 = load(v0);
    long v1 = w0;
    h = v1;
  }

  private void instruction35(int pc) {
    boolean v0 = (((int) a & 0xFF) > 0x99);
    int v1 = ((((machineF() & 0x10) != 0) || ((((int) a & 0xFF) & 15) > 9)) ? 6 : 0);
    int v2 = (((((int) carry & 0xFF) != 0) || v0) ? (v1 | 0x60) : v1);
    boolean v3 = (((int) (a >>> 8) & 0xFF) > 0x99);
    int v4 = ((((machineF() & 0x10) != 0) || ((((int) (a >>> 8) & 0xFF) & 15) > 9)) ? 6 : 0);
    int v5 = (((((int) (carry >>> 8) & 0xFF) != 0) || v3) ? (v4 | 0x60) : v4);
    boolean v6 = (((int) (a >>> 16) & 0xFF) > 0x99);
    int v7 = ((((machineF() & 0x10) != 0) || ((((int) (a >>> 16) & 0xFF) & 15) > 9)) ? 6 : 0);
    int v8 = (((((int) (carry >>> 16) & 0xFF) != 0) || v6) ? (v7 | 0x60) : v7);
    boolean v9 = (((int) (a >>> 24) & 0xFF) > 0x99);
    int v10 = ((((machineF() & 0x10) != 0) || ((((int) (a >>> 24) & 0xFF) & 15) > 9)) ? 6 : 0);
    int v11 = (((((int) (carry >>> 24) & 0xFF) != 0) || v9) ? (v10 | 0x60) : v10);
    boolean v12 = (((int) (a >>> 32) & 0xFF) > 0x99);
    int v13 = ((((machineF() & 0x10) != 0) || ((((int) (a >>> 32) & 0xFF) & 15) > 9)) ? 6 : 0);
    int v14 = (((((int) (carry >>> 32) & 0xFF) != 0) || v12) ? (v13 | 0x60) : v13);
    boolean v15 = (((int) (a >>> 40) & 0xFF) > 0x99);
    int v16 = ((((machineF() & 0x10) != 0) || ((((int) (a >>> 40) & 0xFF) & 15) > 9)) ? 6 : 0);
    int v17 = (((((int) (carry >>> 40) & 0xFF) != 0) || v15) ? (v16 | 0x60) : v16);
    boolean v18 = (((int) (a >>> 48) & 0xFF) > 0x99);
    int v19 = ((((machineF() & 0x10) != 0) || ((((int) (a >>> 48) & 0xFF) & 15) > 9)) ? 6 : 0);
    int v20 = (((((int) (carry >>> 48) & 0xFF) != 0) || v18) ? (v19 | 0x60) : v19);
    boolean v21 = (((int) (a >>> 56) & 0xFF) > 0x99);
    int v22 = ((((machineF() & 0x10) != 0) || ((((int) (a >>> 56) & 0xFF) & 15) > 9)) ? 6 : 0);
    int v23 = (((((int) (carry >>> 56) & 0xFF) != 0) || v21) ? (v22 | 0x60) : v22);
    long v24 = (long) ((((machineF() & 2) != 0) ? ((((int) a & 0xFF) - v2) & 0xFF) : ((((int) a & 0xFF) + v2) & 0xFF)))
        | (long) ((((machineF() & 2) != 0) ? ((((int) (a >>> 8) & 0xFF) - v5) & 0xFF) : ((((int) (a >>> 8) & 0xFF) + v5) & 0xFF))) << 8
        | (long) ((((machineF() & 2) != 0) ? ((((int) (a >>> 16) & 0xFF) - v8) & 0xFF) : ((((int) (a >>> 16) & 0xFF) + v8) & 0xFF))) << 16
        | (long) ((((machineF() & 2) != 0) ? ((((int) (a >>> 24) & 0xFF) - v11) & 0xFF) : ((((int) (a >>> 24) & 0xFF) + v11) & 0xFF))) << 24
        | (long) ((((machineF() & 2) != 0) ? ((((int) (a >>> 32) & 0xFF) - v14) & 0xFF) : ((((int) (a >>> 32) & 0xFF) + v14) & 0xFF))) << 32
        | (long) ((((machineF() & 2) != 0) ? ((((int) (a >>> 40) & 0xFF) - v17) & 0xFF) : ((((int) (a >>> 40) & 0xFF) + v17) & 0xFF))) << 40
        | (long) ((((machineF() & 2) != 0) ? ((((int) (a >>> 48) & 0xFF) - v20) & 0xFF) : ((((int) (a >>> 48) & 0xFF) + v20) & 0xFF))) << 48
        | (long) ((((machineF() & 2) != 0) ? ((((int) (a >>> 56) & 0xFF) - v23) & 0xFF) : ((((int) (a >>> 56) & 0xFF) + v23) & 0xFF))) << 56;
    long v25 = v24;
    long v26 = daaCarries(a, carry);
    long v27 = v26;
    a = v25;
    carry = v27;
  }

  private void instruction36(int pc) {
    long v0 = borrows(h, h, h);
    long v1 = v0;
    long v2 = borrows(v0, l, v0);
    long v3 = add(h, h, v2);
    long v4 = v3;
    long v5 = add(l, l, 0L);
    long v6 = v5;
    carry = v1;
    h = v4;
    l = v6;
  }

  private void instruction37(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v4 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
      at3 = v4;
    } else {
      at3 = at(w1, w0);
    }
    long w2 = load(at3);
    int at5;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v6 = ((int) w1 & 0xFF);
      int v7 = ((int) w0 & 0xFF);
      int v8 = ((v6 << 8) | v7);
      at5 = ((v8 + 1) & 0xFFFF);
    } else {
      int v9 = pc;
      int v10 = v9;
      long high11 = 0, low11 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v12 = ((int) (w1 >>> k) & 0xFF);
        int v13 = ((int) (w0 >>> k) & 0xFF);
        int v14 = ((v12 << 8) | v13);
        int v15 = ((v14 + 1) & 0xFFFF);
        high11 |= (long) (v15 >> 8 & 0xFF) << k;
        low11 |= (long) (v15 & 0xFF) << k;
      }
      at5 = at(high11, low11);
    }
    long w3 = load(at5);
    long v16 = w3;
    long v17 = w2;
    h = v16;
    l = v17;
  }

  private void instruction38(int pc) {
    int v0 = (((((int) h & 0xFF) << 8) | ((int) l & 0xFF)) - 1);
    int v1 = (((((int) (h >>> 8) & 0xFF) << 8) | ((int) (l >>> 8) & 0xFF)) - 1);
    int v2 = (((((int) (h >>> 16) & 0xFF) << 8) | ((int) (l >>> 16) & 0xFF)) - 1);
    int v3 = (((((int) (h >>> 24) & 0xFF) << 8) | ((int) (l >>> 24) & 0xFF)) - 1);
    int v4 = (((((int) (h >>> 32) & 0xFF) << 8) | ((int) (l >>> 32) & 0xFF)) - 1);
    int v5 = (((((int) (h >>> 40) & 0xFF) << 8) | ((int) (l >>> 40) & 0xFF)) - 1);
    int v6 = (((((int) (h >>> 48) & 0xFF) << 8) | ((int) (l >>> 48) & 0xFF)) - 1);
    int v7 = (((((int) (h >>> 56) & 0xFF) << 8) | ((int) (l >>> 56) & 0xFF)) - 1);
    long v8 = (long) (((v0 >> 8) & 0xFF))
        | (long) (((v1 >> 8) & 0xFF)) << 8
        | (long) (((v2 >> 8) & 0xFF)) << 16
        | (long) (((v3 >> 8) & 0xFF)) << 24
        | (long) (((v4 >> 8) & 0xFF)) << 32
        | (long) (((v5 >> 8) & 0xFF)) << 40
        | (long) (((v6 >> 8) & 0xFF)) << 48
        | (long) (((v7 >> 8) & 0xFF)) << 56;
    long v9 = v8;
    long v10 = sub(l, EVERY_PLANE, 0L);
    long v11 = v10;
    h = v9;
    l = v11;
  }

  private void instruction39(int pc) {
    long v0 = add(EVERY_PLANE, l, 0L);
    long v1 = v0;
    l = v1;
  }

  private void instruction40(int pc) {
    long v0 = sub(l, EVERY_PLANE, 0L);
    long v1 = v0;
    l = v1;
  }

  private void instruction41(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    long w0 = load(v0);
    long v1 = w0;
    l = v1;
  }

  private void instruction42(int pc) {
    long v0 = (a ^ inEveryPlane(0xFF));
    a = v0;
  }

  private void instruction43(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      at3 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
    } else {
      at3 = at(w1, w0);
    }
    store(at3, a, -1L);
  }

  private void instruction44(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v4 = add(EVERY_PLANE, w0, 0L);
    store(at0, v4, -1L);
  }

  private void instruction45(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v4 = sub(w0, EVERY_PLANE, 0L);
    store(at0, v4, -1L);
  }

  private void instruction46(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v2 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at1 = (((v2 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v2);
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at1 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    store(at1, w0, -1L);
  }

  private void instruction47(int pc) {
    long v0 = inEveryPlane(1);
    carry = v0;
  }

  private void instruction48(int pc) {
    int v0 = (((int) h & 0xFF) << 8);
    int v1 = ((v0 | ((int) l & 0xFF)) + sp());
    int v2 = (((int) (h >>> 8) & 0xFF) << 8);
    int v3 = ((v2 | ((int) (l >>> 8) & 0xFF)) + sp());
    int v4 = (((int) (h >>> 16) & 0xFF) << 8);
    int v5 = ((v4 | ((int) (l >>> 16) & 0xFF)) + sp());
    int v6 = (((int) (h >>> 24) & 0xFF) << 8);
    int v7 = ((v6 | ((int) (l >>> 24) & 0xFF)) + sp());
    int v8 = (((int) (h >>> 32) & 0xFF) << 8);
    int v9 = ((v8 | ((int) (l >>> 32) & 0xFF)) + sp());
    int v10 = (((int) (h >>> 40) & 0xFF) << 8);
    int v11 = ((v10 | ((int) (l >>> 40) & 0xFF)) + sp());
    int v12 = (((int) (h >>> 48) & 0xFF) << 8);
    int v13 = ((v12 | ((int) (l >>> 48) & 0xFF)) + sp());
    int v14 = (((int) (h >>> 56) & 0xFF) << 8);
    int v15 = ((v14 | ((int) (l >>> 56) & 0xFF)) + sp());
    long v16 = (long) ((((((((v0 & 0x800) >> 4) | (v1 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0))
        | (long) ((((((((v2 & 0x800) >> 4) | (v3 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 8
        | (long) ((((((((v4 & 0x800) >> 4) | (v5 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 16
        | (long) ((((((((v6 & 0x800) >> 4) | (v7 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 24
        | (long) ((((((((v8 & 0x800) >> 4) | (v9 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 32
        | (long) ((((((((v10 & 0x800) >> 4) | (v11 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 40
        | (long) ((((((((v12 & 0x800) >> 4) | (v13 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 48
        | (long) ((((((((v14 & 0x800) >> 4) | (v15 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 56;
    long v17 = v16;
    long v18 = (long) (((v1 >> 8) & 0xFF))
        | (long) (((v3 >> 8) & 0xFF)) << 8
        | (long) (((v5 >> 8) & 0xFF)) << 16
        | (long) (((v7 >> 8) & 0xFF)) << 24
        | (long) (((v9 >> 8) & 0xFF)) << 32
        | (long) (((v11 >> 8) & 0xFF)) << 40
        | (long) (((v13 >> 8) & 0xFF)) << 48
        | (long) (((v15 >> 8) & 0xFF)) << 56;
    long v19 = v18;
    long v20 = (long) ((v1 & 0xFF))
        | (long) ((v3 & 0xFF)) << 8
        | (long) ((v5 & 0xFF)) << 16
        | (long) ((v7 & 0xFF)) << 24
        | (long) ((v9 & 0xFF)) << 32
        | (long) ((v11 & 0xFF)) << 40
        | (long) ((v13 & 0xFF)) << 48
        | (long) ((v15 & 0xFF)) << 56;
    long v21 = v20;
    carry = v17;
    h = v19;
    l = v21;
  }

  private void instruction49(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      at3 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
    } else {
      at3 = at(w1, w0);
    }
    long w2 = load(at3);
    long v4 = w2;
    a = v4;
  }

  private void instruction50(int pc) {
    long v0 = add(EVERY_PLANE, a, 0L);
    long v1 = v0;
    a = v1;
  }

  private void instruction51(int pc) {
    long v0 = sub(a, EVERY_PLANE, 0L);
    long v1 = v0;
    a = v1;
  }

  private void instruction52(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    long w0 = load(v0);
    long v1 = w0;
    a = v1;
  }

  private void instruction53(int pc) {
    long v0 = sub(EVERY_PLANE, 0L, carry);
    long v1 = v0;
    carry = v1;
  }

  private void instruction54(int pc) {
    long v0 = c;
    b = v0;
  }

  private void instruction55(int pc) {
    long v0 = d;
    b = v0;
  }

  private void instruction56(int pc) {
    long v0 = e;
    b = v0;
  }

  private void instruction57(int pc) {
    long v0 = h;
    b = v0;
  }

  private void instruction58(int pc) {
    long v0 = l;
    b = v0;
  }

  private void instruction59(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = w0;
    b = v3;
  }

  private void instruction60(int pc) {
    long v0 = a;
    b = v0;
  }

  private void instruction61(int pc) {
    long v0 = b;
    c = v0;
  }

  private void instruction62(int pc) {
    long v0 = d;
    c = v0;
  }

  private void instruction63(int pc) {
    long v0 = e;
    c = v0;
  }

  private void instruction64(int pc) {
    long v0 = h;
    c = v0;
  }

  private void instruction65(int pc) {
    long v0 = l;
    c = v0;
  }

  private void instruction66(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = w0;
    c = v3;
  }

  private void instruction67(int pc) {
    long v0 = a;
    c = v0;
  }

  private void instruction68(int pc) {
    long v0 = b;
    d = v0;
  }

  private void instruction69(int pc) {
    long v0 = c;
    d = v0;
  }

  private void instruction70(int pc) {
    long v0 = e;
    d = v0;
  }

  private void instruction71(int pc) {
    long v0 = h;
    d = v0;
  }

  private void instruction72(int pc) {
    long v0 = l;
    d = v0;
  }

  private void instruction73(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = w0;
    d = v3;
  }

  private void instruction74(int pc) {
    long v0 = a;
    d = v0;
  }

  private void instruction75(int pc) {
    long v0 = b;
    e = v0;
  }

  private void instruction76(int pc) {
    long v0 = c;
    e = v0;
  }

  private void instruction77(int pc) {
    long v0 = d;
    e = v0;
  }

  private void instruction78(int pc) {
    long v0 = h;
    e = v0;
  }

  private void instruction79(int pc) {
    long v0 = l;
    e = v0;
  }

  private void instruction80(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = w0;
    e = v3;
  }

  private void instruction81(int pc) {
    long v0 = a;
    e = v0;
  }

  private void instruction82(int pc) {
    long v0 = b;
    h = v0;
  }

  private void instruction83(int pc) {
    long v0 = c;
    h = v0;
  }

  private void instruction84(int pc) {
    long v0 = d;
    h = v0;
  }

  private void instruction85(int pc) {
    long v0 = e;
    h = v0;
  }

  private void instruction86(int pc) {
    long v0 = l;
    h = v0;
  }

  private void instruction87(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = w0;
    h = v3;
  }

  private void instruction88(int pc) {
    long v0 = a;
    h = v0;
  }

  private void instruction89(int pc) {
    long v0 = b;
    l = v0;
  }

  private void instruction90(int pc) {
    long v0 = c;
    l = v0;
  }

  private void instruction91(int pc) {
    long v0 = d;
    l = v0;
  }

  private void instruction92(int pc) {
    long v0 = e;
    l = v0;
  }

  private void instruction93(int pc) {
    long v0 = h;
    l = v0;
  }

  private void instruction94(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = w0;
    l = v3;
  }

  private void instruction95(int pc) {
    long v0 = a;
    l = v0;
  }

  private void instruction96(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    store(at0, b, -1L);
  }

  private void instruction97(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    store(at0, c, -1L);
  }

  private void instruction98(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    store(at0, d, -1L);
  }

  private void instruction99(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    store(at0, e, -1L);
  }

  private void instruction100(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    store(at0, h, -1L);
  }

  private void instruction101(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    store(at0, l, -1L);
  }

  private void instruction102(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    store(at0, a, -1L);
  }

  private void instruction103(int pc) {
    long v0 = b;
    a = v0;
  }

  private void instruction104(int pc) {
    long v0 = c;
    a = v0;
  }

  private void instruction105(int pc) {
    long v0 = d;
    a = v0;
  }

  private void instruction106(int pc) {
    long v0 = e;
    a = v0;
  }

  private void instruction107(int pc) {
    long v0 = h;
    a = v0;
  }

  private void instruction108(int pc) {
    long v0 = l;
    a = v0;
  }

  private void instruction109(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = w0;
    a = v3;
  }

  private void instruction110(int pc) {
    long v0 = add(a, b, 0L);
    long v1 = v0;
    long v2 = borrows(v0, a, b);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction111(int pc) {
    long v0 = add(a, c, 0L);
    long v1 = v0;
    long v2 = borrows(v0, a, c);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction112(int pc) {
    long v0 = add(a, d, 0L);
    long v1 = v0;
    long v2 = borrows(v0, a, d);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction113(int pc) {
    long v0 = add(a, e, 0L);
    long v1 = v0;
    long v2 = borrows(v0, a, e);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction114(int pc) {
    long v0 = add(a, h, 0L);
    long v1 = v0;
    long v2 = borrows(v0, a, h);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction115(int pc) {
    long v0 = add(a, l, 0L);
    long v1 = v0;
    long v2 = borrows(v0, a, l);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction116(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = add(a, w0, 0L);
    long v4 = v3;
    long v5 = borrows(v3, a, w0);
    long v6 = v5;
    a = v4;
    carry = v6;
  }

  private void instruction117(int pc) {
    long v0 = add(a, a, 0L);
    long v1 = v0;
    long v2 = borrows(v0, a, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction118(int pc) {
    long v0 = add(b, a, carry);
    long v1 = v0;
    long v2 = borrows(v0, b, a);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction119(int pc) {
    long v0 = add(c, a, carry);
    long v1 = v0;
    long v2 = borrows(v0, c, a);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction120(int pc) {
    long v0 = add(d, a, carry);
    long v1 = v0;
    long v2 = borrows(v0, d, a);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction121(int pc) {
    long v0 = add(e, a, carry);
    long v1 = v0;
    long v2 = borrows(v0, e, a);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction122(int pc) {
    long v0 = add(h, a, carry);
    long v1 = v0;
    long v2 = borrows(v0, h, a);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction123(int pc) {
    long v0 = add(l, a, carry);
    long v1 = v0;
    long v2 = borrows(v0, l, a);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction124(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = add(w0, a, carry);
    long v4 = v3;
    long v5 = borrows(v3, w0, a);
    long v6 = v5;
    a = v4;
    carry = v6;
  }

  private void instruction125(int pc) {
    long v0 = add(a, a, carry);
    long v1 = v0;
    long v2 = borrows(v0, a, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction126(int pc) {
    long v0 = sub(a, b, 0L);
    long v1 = v0;
    long v2 = borrows(a, b, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction127(int pc) {
    long v0 = sub(a, c, 0L);
    long v1 = v0;
    long v2 = borrows(a, c, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction128(int pc) {
    long v0 = sub(a, d, 0L);
    long v1 = v0;
    long v2 = borrows(a, d, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction129(int pc) {
    long v0 = sub(a, e, 0L);
    long v1 = v0;
    long v2 = borrows(a, e, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction130(int pc) {
    long v0 = sub(a, h, 0L);
    long v1 = v0;
    long v2 = borrows(a, h, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction131(int pc) {
    long v0 = sub(a, l, 0L);
    long v1 = v0;
    long v2 = borrows(a, l, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction132(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = sub(a, w0, 0L);
    long v4 = v3;
    long v5 = borrows(a, w0, v3);
    long v6 = v5;
    a = v4;
    carry = v6;
  }

  private void instruction133(int pc) {
    long v0 = add(0L, 0L, 0L);
    long v1 = v0;
    long v2 = add(v0, v0, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction134(int pc) {
    long v0 = sub(a, b, carry);
    long v1 = v0;
    long v2 = borrows(a, b, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction135(int pc) {
    long v0 = sub(a, c, carry);
    long v1 = v0;
    long v2 = borrows(a, c, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction136(int pc) {
    long v0 = sub(a, d, carry);
    long v1 = v0;
    long v2 = borrows(a, d, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction137(int pc) {
    long v0 = sub(a, e, carry);
    long v1 = v0;
    long v2 = borrows(a, e, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction138(int pc) {
    long v0 = sub(a, h, carry);
    long v1 = v0;
    long v2 = borrows(a, h, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction139(int pc) {
    long v0 = sub(a, l, carry);
    long v1 = v0;
    long v2 = borrows(a, l, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction140(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = sub(a, w0, carry);
    long v4 = v3;
    long v5 = borrows(a, w0, v3);
    long v6 = v5;
    a = v4;
    carry = v6;
  }

  private void instruction141(int pc) {
    long v0 = sub(a, a, carry);
    long v1 = v0;
    long v2 = add(carry, v0, carry);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction142(int pc) {
    long v0 = (b & a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction143(int pc) {
    long v0 = (c & a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction144(int pc) {
    long v0 = (d & a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction145(int pc) {
    long v0 = (e & a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction146(int pc) {
    long v0 = (h & a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction147(int pc) {
    long v0 = (l & a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction148(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = (w0 & a);
    long v4 = inEveryPlane(0);
    a = v3;
    carry = v4;
  }

  private void instruction149(int pc) {
    long v0 = (a & a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction150(int pc) {
    long v0 = (b ^ a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction151(int pc) {
    long v0 = (c ^ a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction152(int pc) {
    long v0 = (d ^ a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction153(int pc) {
    long v0 = (e ^ a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction154(int pc) {
    long v0 = (h ^ a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction155(int pc) {
    long v0 = (l ^ a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction156(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = (w0 ^ a);
    long v4 = inEveryPlane(0);
    a = v3;
    carry = v4;
  }

  private void instruction157(int pc) {
    long v0 = (a ^ a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction158(int pc) {
    long v0 = (b | a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction159(int pc) {
    long v0 = (c | a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction160(int pc) {
    long v0 = (d | a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction161(int pc) {
    long v0 = (e | a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction162(int pc) {
    long v0 = (h | a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction163(int pc) {
    long v0 = (l | a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction164(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = (w0 | a);
    long v4 = inEveryPlane(0);
    a = v3;
    carry = v4;
  }

  private void instruction165(int pc) {
    long v0 = (a | a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction166(int pc) {
    long v0 = sub(a, b, 0L);
    long v1 = borrows(a, b, v0);
    long v2 = v1;
    carry = v2;
  }

  private void instruction167(int pc) {
    long v0 = sub(a, c, 0L);
    long v1 = borrows(a, c, v0);
    long v2 = v1;
    carry = v2;
  }

  private void instruction168(int pc) {
    long v0 = sub(a, d, 0L);
    long v1 = borrows(a, d, v0);
    long v2 = v1;
    carry = v2;
  }

  private void instruction169(int pc) {
    long v0 = sub(a, e, 0L);
    long v1 = borrows(a, e, v0);
    long v2 = v1;
    carry = v2;
  }

  private void instruction170(int pc) {
    long v0 = sub(a, h, 0L);
    long v1 = borrows(a, h, v0);
    long v2 = v1;
    carry = v2;
  }

  private void instruction171(int pc) {
    long v0 = sub(a, l, 0L);
    long v1 = borrows(a, l, v0);
    long v2 = v1;
    carry = v2;
  }

  private void instruction172(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = sub(a, w0, 0L);
    long v4 = borrows(a, w0, v3);
    long v5 = v4;
    carry = v5;
  }

  private void instruction173(int pc) {
    long v0 = add(0L, 0L, 0L);
    long v1 = add(v0, v0, v0);
    long v2 = v1;
    carry = v2;
  }

  private void instruction174(int pc) {
    int v0 = sp();
    long w0 = load(v0);
    int v1 = ((sp() + 1) & 0xFFFF);
    long w1 = load(v1);
    long v2 = w1;
    long v3 = w0;
    b = v2;
    c = v3;
  }

  private void instruction175(int pc) {
    int v0 = (pc + 3);
    int v1 = ((sp() - 2) & 0xFFFF);
    int v2 = ((v1 + 1) & 0xFFFF);
    if (!(((machineF() & 0x40) == 0x40))) store(v2, inEveryPlane(((v0 >> 8) & 0xFF)), -1L);
    int v3 = v1;
    if (!(((machineF() & 0x40) == 0x40))) store(v3, inEveryPlane((v0 & 0xFF)), -1L);
  }

  private void instruction176(int pc) {
    int v0 = ((sp() - 2) & 0xFFFF);
    int v1 = ((v0 + 1) & 0xFFFF);
    store(v1, b, -1L);
    int v2 = v0;
    store(v2, c, -1L);
  }

  private void instruction177(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    long w0 = load(v0);
    long v1 = add(a, w0, 0L);
    long v2 = v1;
    long v3 = borrows(v1, a, w0);
    long v4 = v3;
    a = v2;
    carry = v4;
  }

  private void instruction178(int pc) {
    int v0 = (pc + 1);
    int v1 = ((sp() - 2) & 0xFFFF);
    int v2 = ((v1 + 1) & 0xFFFF);
    store(v2, inEveryPlane(((v0 >> 8) & 0xFF)), -1L);
    int v3 = v1;
    store(v3, inEveryPlane((v0 & 0xFF)), -1L);
  }

  private void instruction179(int pc) {
    long v0 = borrows(b, b, b);
    long v1 = add(b, b, v0);
    long v2 = v1;
    long v3 = borrows(v1, b, v1);
    long v4 = v3;
    b = v2;
    carry = v4;
  }

  private void instruction180(int pc) {
    long v0 = borrows(c, c, c);
    long v1 = add(c, c, v0);
    long v2 = v1;
    long v3 = borrows(v1, c, v1);
    long v4 = v3;
    c = v2;
    carry = v4;
  }

  private void instruction181(int pc) {
    long v0 = borrows(d, d, d);
    long v1 = add(d, d, v0);
    long v2 = v1;
    long v3 = borrows(v1, d, v1);
    long v4 = v3;
    d = v2;
    carry = v4;
  }

  private void instruction182(int pc) {
    long v0 = borrows(e, e, e);
    long v1 = add(e, e, v0);
    long v2 = v1;
    long v3 = borrows(v1, e, v1);
    long v4 = v3;
    e = v2;
    carry = v4;
  }

  private void instruction183(int pc) {
    long v0 = borrows(h, h, h);
    long v1 = add(h, h, v0);
    long v2 = borrows(v1, h, v1);
    long v3 = v2;
    long v4 = v1;
    carry = v3;
    h = v4;
  }

  private void instruction184(int pc) {
    long v0 = borrows(l, l, l);
    long v1 = add(l, l, v0);
    long v2 = borrows(v1, l, v1);
    long v3 = v2;
    long v4 = v1;
    carry = v3;
    l = v4;
  }

  private void instruction185(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v4 = borrows(w0, w0, w0);
    long v5 = add(w0, w0, v4);
    store(at0, v5, -1L);
    long v6 = borrows(v5, w0, v5);
    long v7 = v6;
    carry = v7;
  }

  private void instruction186(int pc) {
    long v0 = bottom(b);
    long v1 = shiftedRight(b, v0);
    long v2 = v1;
    long v3 = (b & inEveryPlane(1));
    b = v2;
    carry = v3;
  }

  private void instruction187(int pc) {
    long v0 = bottom(c);
    long v1 = shiftedRight(c, v0);
    long v2 = v1;
    long v3 = (c & inEveryPlane(1));
    c = v2;
    carry = v3;
  }

  private void instruction188(int pc) {
    long v0 = bottom(d);
    long v1 = shiftedRight(d, v0);
    long v2 = v1;
    long v3 = (d & inEveryPlane(1));
    d = v2;
    carry = v3;
  }

  private void instruction189(int pc) {
    long v0 = bottom(e);
    long v1 = shiftedRight(e, v0);
    long v2 = v1;
    long v3 = (e & inEveryPlane(1));
    e = v2;
    carry = v3;
  }

  private void instruction190(int pc) {
    long v0 = (h & inEveryPlane(1));
    long v1 = bottom(h);
    long v2 = shiftedRight(h, v1);
    long v3 = v2;
    carry = v0;
    h = v3;
  }

  private void instruction191(int pc) {
    long v0 = (l & inEveryPlane(1));
    long v1 = bottom(l);
    long v2 = shiftedRight(l, v1);
    long v3 = v2;
    carry = v0;
    l = v3;
  }

  private void instruction192(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v4 = bottom(w0);
    long v5 = shiftedRight(w0, v4);
    store(at0, v5, -1L);
    long v6 = (w0 & inEveryPlane(1));
    carry = v6;
  }

  private void instruction193(int pc) {
    long v0 = add(b, b, carry);
    long v1 = v0;
    long v2 = borrows(b, b, b);
    long v3 = add(b, b, v2);
    long v4 = borrows(v3, b, v3);
    long v5 = v4;
    b = v1;
    carry = v5;
  }

  private void instruction194(int pc) {
    long v0 = add(c, c, carry);
    long v1 = v0;
    long v2 = borrows(c, c, c);
    long v3 = add(c, c, v2);
    long v4 = borrows(v3, c, v3);
    long v5 = v4;
    c = v1;
    carry = v5;
  }

  private void instruction195(int pc) {
    long v0 = add(d, d, carry);
    long v1 = v0;
    long v2 = borrows(d, d, d);
    long v3 = add(d, d, v2);
    long v4 = borrows(v3, d, v3);
    long v5 = v4;
    d = v1;
    carry = v5;
  }

  private void instruction196(int pc) {
    long v0 = add(e, e, carry);
    long v1 = v0;
    long v2 = borrows(e, e, e);
    long v3 = add(e, e, v2);
    long v4 = borrows(v3, e, v3);
    long v5 = v4;
    e = v1;
    carry = v5;
  }

  private void instruction197(int pc) {
    long v0 = borrows(h, h, h);
    long v1 = add(h, h, v0);
    long v2 = borrows(v1, h, v1);
    long v3 = v2;
    long v4 = add(h, h, carry);
    long v5 = v4;
    carry = v3;
    h = v5;
  }

  private void instruction198(int pc) {
    long v0 = borrows(l, l, l);
    long v1 = add(l, l, v0);
    long v2 = borrows(v1, l, v1);
    long v3 = v2;
    long v4 = add(l, l, carry);
    long v5 = v4;
    carry = v3;
    l = v5;
  }

  private void instruction199(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v4 = add(w0, w0, carry);
    store(at0, v4, -1L);
    long v5 = borrows(w0, w0, w0);
    long v6 = add(w0, w0, v5);
    long v7 = borrows(v6, w0, v6);
    long v8 = v7;
    carry = v8;
  }

  private void instruction200(int pc) {
    long v0 = shiftedRight(b, carry);
    long v1 = v0;
    long v2 = (b & inEveryPlane(1));
    b = v1;
    carry = v2;
  }

  private void instruction201(int pc) {
    long v0 = shiftedRight(c, carry);
    long v1 = v0;
    long v2 = (c & inEveryPlane(1));
    c = v1;
    carry = v2;
  }

  private void instruction202(int pc) {
    long v0 = shiftedRight(d, carry);
    long v1 = v0;
    long v2 = (d & inEveryPlane(1));
    d = v1;
    carry = v2;
  }

  private void instruction203(int pc) {
    long v0 = shiftedRight(e, carry);
    long v1 = v0;
    long v2 = (e & inEveryPlane(1));
    e = v1;
    carry = v2;
  }

  private void instruction204(int pc) {
    long v0 = (h & inEveryPlane(1));
    long v1 = shiftedRight(h, carry);
    long v2 = v1;
    carry = v0;
    h = v2;
  }

  private void instruction205(int pc) {
    long v0 = (l & inEveryPlane(1));
    long v1 = shiftedRight(l, carry);
    long v2 = v1;
    carry = v0;
    l = v2;
  }

  private void instruction206(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v4 = shiftedRight(w0, carry);
    store(at0, v4, -1L);
    long v5 = (w0 & inEveryPlane(1));
    carry = v5;
  }

  private void instruction207(int pc) {
    long v0 = add(b, b, 0L);
    long v1 = v0;
    long v2 = borrows(b, b, b);
    long v3 = add(b, b, v2);
    long v4 = borrows(v3, b, v3);
    long v5 = v4;
    b = v1;
    carry = v5;
  }

  private void instruction208(int pc) {
    long v0 = add(c, c, 0L);
    long v1 = v0;
    long v2 = borrows(c, c, c);
    long v3 = add(c, c, v2);
    long v4 = borrows(v3, c, v3);
    long v5 = v4;
    c = v1;
    carry = v5;
  }

  private void instruction209(int pc) {
    long v0 = add(d, d, 0L);
    long v1 = v0;
    long v2 = borrows(d, d, d);
    long v3 = add(d, d, v2);
    long v4 = borrows(v3, d, v3);
    long v5 = v4;
    d = v1;
    carry = v5;
  }

  private void instruction210(int pc) {
    long v0 = add(e, e, 0L);
    long v1 = v0;
    long v2 = borrows(e, e, e);
    long v3 = add(e, e, v2);
    long v4 = borrows(v3, e, v3);
    long v5 = v4;
    e = v1;
    carry = v5;
  }

  private void instruction211(int pc) {
    long v0 = borrows(h, h, h);
    long v1 = add(h, h, v0);
    long v2 = borrows(v1, h, v1);
    long v3 = v2;
    long v4 = add(h, h, 0L);
    long v5 = v4;
    carry = v3;
    h = v5;
  }

  private void instruction212(int pc) {
    long v0 = borrows(l, l, l);
    long v1 = add(l, l, v0);
    long v2 = borrows(v1, l, v1);
    long v3 = v2;
    long v4 = add(l, l, 0L);
    long v5 = v4;
    carry = v3;
    l = v5;
  }

  private void instruction213(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v4 = add(w0, w0, 0L);
    store(at0, v4, -1L);
    long v5 = borrows(w0, w0, w0);
    long v6 = add(w0, w0, v5);
    long v7 = borrows(v6, w0, v6);
    long v8 = v7;
    carry = v8;
  }

  private void instruction214(int pc) {
    long v0 = add(a, a, 0L);
    long v1 = v0;
    long v2 = borrows(a, a, a);
    long v3 = add(a, a, v2);
    long v4 = borrows(v3, a, v3);
    long v5 = v4;
    a = v1;
    carry = v5;
  }

  private void instruction215(int pc) {
    long v0 = borrows(b, b, b);
    long v1 = shiftedRight(b, v0);
    long v2 = v1;
    long v3 = (b & inEveryPlane(1));
    b = v2;
    carry = v3;
  }

  private void instruction216(int pc) {
    long v0 = borrows(c, c, c);
    long v1 = shiftedRight(c, v0);
    long v2 = v1;
    long v3 = (c & inEveryPlane(1));
    c = v2;
    carry = v3;
  }

  private void instruction217(int pc) {
    long v0 = borrows(d, d, d);
    long v1 = shiftedRight(d, v0);
    long v2 = v1;
    long v3 = (d & inEveryPlane(1));
    d = v2;
    carry = v3;
  }

  private void instruction218(int pc) {
    long v0 = borrows(e, e, e);
    long v1 = shiftedRight(e, v0);
    long v2 = v1;
    long v3 = (e & inEveryPlane(1));
    e = v2;
    carry = v3;
  }

  private void instruction219(int pc) {
    long v0 = (h & inEveryPlane(1));
    long v1 = borrows(h, h, h);
    long v2 = shiftedRight(h, v1);
    long v3 = v2;
    carry = v0;
    h = v3;
  }

  private void instruction220(int pc) {
    long v0 = (l & inEveryPlane(1));
    long v1 = borrows(l, l, l);
    long v2 = shiftedRight(l, v1);
    long v3 = v2;
    carry = v0;
    l = v3;
  }

  private void instruction221(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v4 = borrows(w0, w0, w0);
    long v5 = shiftedRight(w0, v4);
    store(at0, v5, -1L);
    long v6 = (w0 & inEveryPlane(1));
    carry = v6;
  }

  private void instruction222(int pc) {
    long v0 = borrows(a, a, a);
    long v1 = shiftedRight(a, v0);
    long v2 = v1;
    long v3 = (a & inEveryPlane(1));
    a = v2;
    carry = v3;
  }

  private void instruction223(int pc) {
    long v0 = add(b, b, EVERY_PLANE);
    long v1 = v0;
    long v2 = borrows(b, b, b);
    long v3 = add(b, b, v2);
    long v4 = borrows(v3, b, v3);
    long v5 = v4;
    b = v1;
    carry = v5;
  }

  private void instruction224(int pc) {
    long v0 = add(c, c, EVERY_PLANE);
    long v1 = v0;
    long v2 = borrows(c, c, c);
    long v3 = add(c, c, v2);
    long v4 = borrows(v3, c, v3);
    long v5 = v4;
    c = v1;
    carry = v5;
  }

  private void instruction225(int pc) {
    long v0 = add(d, d, EVERY_PLANE);
    long v1 = v0;
    long v2 = borrows(d, d, d);
    long v3 = add(d, d, v2);
    long v4 = borrows(v3, d, v3);
    long v5 = v4;
    d = v1;
    carry = v5;
  }

  private void instruction226(int pc) {
    long v0 = add(e, e, EVERY_PLANE);
    long v1 = v0;
    long v2 = borrows(e, e, e);
    long v3 = add(e, e, v2);
    long v4 = borrows(v3, e, v3);
    long v5 = v4;
    e = v1;
    carry = v5;
  }

  private void instruction227(int pc) {
    long v0 = borrows(h, h, h);
    long v1 = add(h, h, v0);
    long v2 = borrows(v1, h, v1);
    long v3 = v2;
    long v4 = add(h, h, EVERY_PLANE);
    long v5 = v4;
    carry = v3;
    h = v5;
  }

  private void instruction228(int pc) {
    long v0 = borrows(l, l, l);
    long v1 = add(l, l, v0);
    long v2 = borrows(v1, l, v1);
    long v3 = v2;
    long v4 = add(l, l, EVERY_PLANE);
    long v5 = v4;
    carry = v3;
    l = v5;
  }

  private void instruction229(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v4 = add(w0, w0, EVERY_PLANE);
    store(at0, v4, -1L);
    long v5 = borrows(w0, w0, w0);
    long v6 = add(w0, w0, v5);
    long v7 = borrows(v6, w0, v6);
    long v8 = v7;
    carry = v8;
  }

  private void instruction230(int pc) {
    long v0 = add(a, a, EVERY_PLANE);
    long v1 = v0;
    long v2 = borrows(a, a, a);
    long v3 = add(a, a, v2);
    long v4 = borrows(v3, a, v3);
    long v5 = v4;
    a = v1;
    carry = v5;
  }

  private void instruction231(int pc) {
    long v0 = shiftedRight(b, 0L);
    long v1 = v0;
    long v2 = (b & inEveryPlane(1));
    b = v1;
    carry = v2;
  }

  private void instruction232(int pc) {
    long v0 = shiftedRight(c, 0L);
    long v1 = v0;
    long v2 = (c & inEveryPlane(1));
    c = v1;
    carry = v2;
  }

  private void instruction233(int pc) {
    long v0 = shiftedRight(d, 0L);
    long v1 = v0;
    long v2 = (d & inEveryPlane(1));
    d = v1;
    carry = v2;
  }

  private void instruction234(int pc) {
    long v0 = shiftedRight(e, 0L);
    long v1 = v0;
    long v2 = (e & inEveryPlane(1));
    e = v1;
    carry = v2;
  }

  private void instruction235(int pc) {
    long v0 = (h & inEveryPlane(1));
    long v1 = shiftedRight(h, 0L);
    long v2 = v1;
    carry = v0;
    h = v2;
  }

  private void instruction236(int pc) {
    long v0 = (l & inEveryPlane(1));
    long v1 = shiftedRight(l, 0L);
    long v2 = v1;
    carry = v0;
    l = v2;
  }

  private void instruction237(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v4 = shiftedRight(w0, 0L);
    store(at0, v4, -1L);
    long v5 = (w0 & inEveryPlane(1));
    carry = v5;
  }

  private void instruction238(int pc) {
    long v0 = shiftedRight(a, 0L);
    long v1 = v0;
    long v2 = (a & inEveryPlane(1));
    a = v1;
    carry = v2;
  }

  private void instruction239(int pc) {
    long v0 = (b & inEveryPlane(0xFE));
    b = v0;
  }

  private void instruction240(int pc) {
    long v0 = (c & inEveryPlane(0xFE));
    c = v0;
  }

  private void instruction241(int pc) {
    long v0 = (d & inEveryPlane(0xFE));
    d = v0;
  }

  private void instruction242(int pc) {
    long v0 = (e & inEveryPlane(0xFE));
    e = v0;
  }

  private void instruction243(int pc) {
    long v0 = (h & inEveryPlane(0xFE));
    h = v0;
  }

  private void instruction244(int pc) {
    long v0 = (l & inEveryPlane(0xFE));
    l = v0;
  }

  private void instruction245(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    store(at0, (w0 & inEveryPlane(0xFE)), -1L);
  }

  private void instruction246(int pc) {
    long v0 = (a & inEveryPlane(0xFE));
    a = v0;
  }

  private void instruction247(int pc) {
    long v0 = (b & inEveryPlane(0xFD));
    b = v0;
  }

  private void instruction248(int pc) {
    long v0 = (c & inEveryPlane(0xFD));
    c = v0;
  }

  private void instruction249(int pc) {
    long v0 = (d & inEveryPlane(0xFD));
    d = v0;
  }

  private void instruction250(int pc) {
    long v0 = (e & inEveryPlane(0xFD));
    e = v0;
  }

  private void instruction251(int pc) {
    long v0 = (h & inEveryPlane(0xFD));
    h = v0;
  }

  private void instruction252(int pc) {
    long v0 = (l & inEveryPlane(0xFD));
    l = v0;
  }

  private void instruction253(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    store(at0, (w0 & inEveryPlane(0xFD)), -1L);
  }

  private void instruction254(int pc) {
    long v0 = (a & inEveryPlane(0xFD));
    a = v0;
  }

  private void instruction255(int pc) {
    long v0 = (b & inEveryPlane(0xFB));
    b = v0;
  }

  private void instruction256(int pc) {
    long v0 = (c & inEveryPlane(0xFB));
    c = v0;
  }

  private void instruction257(int pc) {
    long v0 = (d & inEveryPlane(0xFB));
    d = v0;
  }

  private void instruction258(int pc) {
    long v0 = (e & inEveryPlane(0xFB));
    e = v0;
  }

  private void instruction259(int pc) {
    long v0 = (h & inEveryPlane(0xFB));
    h = v0;
  }

  private void instruction260(int pc) {
    long v0 = (l & inEveryPlane(0xFB));
    l = v0;
  }

  private void instruction261(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    store(at0, (w0 & inEveryPlane(0xFB)), -1L);
  }

  private void instruction262(int pc) {
    long v0 = (a & inEveryPlane(0xFB));
    a = v0;
  }

  private void instruction263(int pc) {
    long v0 = (b & inEveryPlane(0xF7));
    b = v0;
  }

  private void instruction264(int pc) {
    long v0 = (c & inEveryPlane(0xF7));
    c = v0;
  }

  private void instruction265(int pc) {
    long v0 = (d & inEveryPlane(0xF7));
    d = v0;
  }

  private void instruction266(int pc) {
    long v0 = (e & inEveryPlane(0xF7));
    e = v0;
  }

  private void instruction267(int pc) {
    long v0 = (h & inEveryPlane(0xF7));
    h = v0;
  }

  private void instruction268(int pc) {
    long v0 = (l & inEveryPlane(0xF7));
    l = v0;
  }

  private void instruction269(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    store(at0, (w0 & inEveryPlane(0xF7)), -1L);
  }

  private void instruction270(int pc) {
    long v0 = (a & inEveryPlane(0xF7));
    a = v0;
  }

  private void instruction271(int pc) {
    long v0 = (b & inEveryPlane(0xEF));
    b = v0;
  }

  private void instruction272(int pc) {
    long v0 = (c & inEveryPlane(0xEF));
    c = v0;
  }

  private void instruction273(int pc) {
    long v0 = (d & inEveryPlane(0xEF));
    d = v0;
  }

  private void instruction274(int pc) {
    long v0 = (e & inEveryPlane(0xEF));
    e = v0;
  }

  private void instruction275(int pc) {
    long v0 = (h & inEveryPlane(0xEF));
    h = v0;
  }

  private void instruction276(int pc) {
    long v0 = (l & inEveryPlane(0xEF));
    l = v0;
  }

  private void instruction277(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    store(at0, (w0 & inEveryPlane(0xEF)), -1L);
  }

  private void instruction278(int pc) {
    long v0 = (a & inEveryPlane(0xEF));
    a = v0;
  }

  private void instruction279(int pc) {
    long v0 = (b & inEveryPlane(0xDF));
    b = v0;
  }

  private void instruction280(int pc) {
    long v0 = (c & inEveryPlane(0xDF));
    c = v0;
  }

  private void instruction281(int pc) {
    long v0 = (d & inEveryPlane(0xDF));
    d = v0;
  }

  private void instruction282(int pc) {
    long v0 = (e & inEveryPlane(0xDF));
    e = v0;
  }

  private void instruction283(int pc) {
    long v0 = (h & inEveryPlane(0xDF));
    h = v0;
  }

  private void instruction284(int pc) {
    long v0 = (l & inEveryPlane(0xDF));
    l = v0;
  }

  private void instruction285(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    store(at0, (w0 & inEveryPlane(0xDF)), -1L);
  }

  private void instruction286(int pc) {
    long v0 = (a & inEveryPlane(0xDF));
    a = v0;
  }

  private void instruction287(int pc) {
    long v0 = (b & inEveryPlane(0xBF));
    b = v0;
  }

  private void instruction288(int pc) {
    long v0 = (c & inEveryPlane(0xBF));
    c = v0;
  }

  private void instruction289(int pc) {
    long v0 = (d & inEveryPlane(0xBF));
    d = v0;
  }

  private void instruction290(int pc) {
    long v0 = (e & inEveryPlane(0xBF));
    e = v0;
  }

  private void instruction291(int pc) {
    long v0 = (h & inEveryPlane(0xBF));
    h = v0;
  }

  private void instruction292(int pc) {
    long v0 = (l & inEveryPlane(0xBF));
    l = v0;
  }

  private void instruction293(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    store(at0, (w0 & inEveryPlane(0xBF)), -1L);
  }

  private void instruction294(int pc) {
    long v0 = (a & inEveryPlane(0xBF));
    a = v0;
  }

  private void instruction295(int pc) {
    long v0 = (b & inEveryPlane(0x7F));
    b = v0;
  }

  private void instruction296(int pc) {
    long v0 = (c & inEveryPlane(0x7F));
    c = v0;
  }

  private void instruction297(int pc) {
    long v0 = (d & inEveryPlane(0x7F));
    d = v0;
  }

  private void instruction298(int pc) {
    long v0 = (e & inEveryPlane(0x7F));
    e = v0;
  }

  private void instruction299(int pc) {
    long v0 = (h & inEveryPlane(0x7F));
    h = v0;
  }

  private void instruction300(int pc) {
    long v0 = (l & inEveryPlane(0x7F));
    l = v0;
  }

  private void instruction301(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    store(at0, (w0 & inEveryPlane(0x7F)), -1L);
  }

  private void instruction302(int pc) {
    long v0 = (a & inEveryPlane(0x7F));
    a = v0;
  }

  private void instruction303(int pc) {
    long v0 = (b | inEveryPlane(1));
    b = v0;
  }

  private void instruction304(int pc) {
    long v0 = (c | inEveryPlane(1));
    c = v0;
  }

  private void instruction305(int pc) {
    long v0 = (d | inEveryPlane(1));
    d = v0;
  }

  private void instruction306(int pc) {
    long v0 = (e | inEveryPlane(1));
    e = v0;
  }

  private void instruction307(int pc) {
    long v0 = (h | inEveryPlane(1));
    h = v0;
  }

  private void instruction308(int pc) {
    long v0 = (l | inEveryPlane(1));
    l = v0;
  }

  private void instruction309(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    store(at0, (w0 | inEveryPlane(1)), -1L);
  }

  private void instruction310(int pc) {
    long v0 = (a | inEveryPlane(1));
    a = v0;
  }

  private void instruction311(int pc) {
    long v0 = (b | inEveryPlane(2));
    b = v0;
  }

  private void instruction312(int pc) {
    long v0 = (c | inEveryPlane(2));
    c = v0;
  }

  private void instruction313(int pc) {
    long v0 = (d | inEveryPlane(2));
    d = v0;
  }

  private void instruction314(int pc) {
    long v0 = (e | inEveryPlane(2));
    e = v0;
  }

  private void instruction315(int pc) {
    long v0 = (h | inEveryPlane(2));
    h = v0;
  }

  private void instruction316(int pc) {
    long v0 = (l | inEveryPlane(2));
    l = v0;
  }

  private void instruction317(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    store(at0, (w0 | inEveryPlane(2)), -1L);
  }

  private void instruction318(int pc) {
    long v0 = (a | inEveryPlane(2));
    a = v0;
  }

  private void instruction319(int pc) {
    long v0 = (b | inEveryPlane(4));
    b = v0;
  }

  private void instruction320(int pc) {
    long v0 = (c | inEveryPlane(4));
    c = v0;
  }

  private void instruction321(int pc) {
    long v0 = (d | inEveryPlane(4));
    d = v0;
  }

  private void instruction322(int pc) {
    long v0 = (e | inEveryPlane(4));
    e = v0;
  }

  private void instruction323(int pc) {
    long v0 = (h | inEveryPlane(4));
    h = v0;
  }

  private void instruction324(int pc) {
    long v0 = (l | inEveryPlane(4));
    l = v0;
  }

  private void instruction325(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    store(at0, (w0 | inEveryPlane(4)), -1L);
  }

  private void instruction326(int pc) {
    long v0 = (a | inEveryPlane(4));
    a = v0;
  }

  private void instruction327(int pc) {
    long v0 = (b | inEveryPlane(8));
    b = v0;
  }

  private void instruction328(int pc) {
    long v0 = (c | inEveryPlane(8));
    c = v0;
  }

  private void instruction329(int pc) {
    long v0 = (d | inEveryPlane(8));
    d = v0;
  }

  private void instruction330(int pc) {
    long v0 = (e | inEveryPlane(8));
    e = v0;
  }

  private void instruction331(int pc) {
    long v0 = (h | inEveryPlane(8));
    h = v0;
  }

  private void instruction332(int pc) {
    long v0 = (l | inEveryPlane(8));
    l = v0;
  }

  private void instruction333(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    store(at0, (w0 | inEveryPlane(8)), -1L);
  }

  private void instruction334(int pc) {
    long v0 = (a | inEveryPlane(8));
    a = v0;
  }

  private void instruction335(int pc) {
    long v0 = (b | inEveryPlane(0x10));
    b = v0;
  }

  private void instruction336(int pc) {
    long v0 = (c | inEveryPlane(0x10));
    c = v0;
  }

  private void instruction337(int pc) {
    long v0 = (d | inEveryPlane(0x10));
    d = v0;
  }

  private void instruction338(int pc) {
    long v0 = (e | inEveryPlane(0x10));
    e = v0;
  }

  private void instruction339(int pc) {
    long v0 = (h | inEveryPlane(0x10));
    h = v0;
  }

  private void instruction340(int pc) {
    long v0 = (l | inEveryPlane(0x10));
    l = v0;
  }

  private void instruction341(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    store(at0, (w0 | inEveryPlane(0x10)), -1L);
  }

  private void instruction342(int pc) {
    long v0 = (a | inEveryPlane(0x10));
    a = v0;
  }

  private void instruction343(int pc) {
    long v0 = (b | inEveryPlane(0x20));
    b = v0;
  }

  private void instruction344(int pc) {
    long v0 = (c | inEveryPlane(0x20));
    c = v0;
  }

  private void instruction345(int pc) {
    long v0 = (d | inEveryPlane(0x20));
    d = v0;
  }

  private void instruction346(int pc) {
    long v0 = (e | inEveryPlane(0x20));
    e = v0;
  }

  private void instruction347(int pc) {
    long v0 = (h | inEveryPlane(0x20));
    h = v0;
  }

  private void instruction348(int pc) {
    long v0 = (l | inEveryPlane(0x20));
    l = v0;
  }

  private void instruction349(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    store(at0, (w0 | inEveryPlane(0x20)), -1L);
  }

  private void instruction350(int pc) {
    long v0 = (a | inEveryPlane(0x20));
    a = v0;
  }

  private void instruction351(int pc) {
    long v0 = (b | inEveryPlane(0x40));
    b = v0;
  }

  private void instruction352(int pc) {
    long v0 = (c | inEveryPlane(0x40));
    c = v0;
  }

  private void instruction353(int pc) {
    long v0 = (d | inEveryPlane(0x40));
    d = v0;
  }

  private void instruction354(int pc) {
    long v0 = (e | inEveryPlane(0x40));
    e = v0;
  }

  private void instruction355(int pc) {
    long v0 = (h | inEveryPlane(0x40));
    h = v0;
  }

  private void instruction356(int pc) {
    long v0 = (l | inEveryPlane(0x40));
    l = v0;
  }

  private void instruction357(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    store(at0, (w0 | inEveryPlane(0x40)), -1L);
  }

  private void instruction358(int pc) {
    long v0 = (a | inEveryPlane(0x40));
    a = v0;
  }

  private void instruction359(int pc) {
    long v0 = (b | inEveryPlane(0x80));
    b = v0;
  }

  private void instruction360(int pc) {
    long v0 = (c | inEveryPlane(0x80));
    c = v0;
  }

  private void instruction361(int pc) {
    long v0 = (d | inEveryPlane(0x80));
    d = v0;
  }

  private void instruction362(int pc) {
    long v0 = (e | inEveryPlane(0x80));
    e = v0;
  }

  private void instruction363(int pc) {
    long v0 = (h | inEveryPlane(0x80));
    h = v0;
  }

  private void instruction364(int pc) {
    long v0 = (l | inEveryPlane(0x80));
    l = v0;
  }

  private void instruction365(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      int v2 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
      at0 = v2;
    } else {
      boolean v3 = alignment.takesTheMachines(hl());
      at0 = at((v3 ? inEveryPlane((hl() >> 8)) : h), (v3 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    store(at0, (w0 | inEveryPlane(0x80)), -1L);
  }

  private void instruction366(int pc) {
    long v0 = (a | inEveryPlane(0x80));
    a = v0;
  }

  private void instruction367(int pc) {
    int v0 = (pc + 3);
    int v1 = ((sp() - 2) & 0xFFFF);
    int v2 = ((v1 + 1) & 0xFFFF);
    if (((machineF() & 0x40) == 0x40)) store(v2, inEveryPlane(((v0 >> 8) & 0xFF)), -1L);
    int v3 = v1;
    if (((machineF() & 0x40) == 0x40)) store(v3, inEveryPlane((v0 & 0xFF)), -1L);
  }

  private void instruction368(int pc) {
    int v0 = (pc + 3);
    int v1 = ((sp() - 2) & 0xFFFF);
    int v2 = ((v1 + 1) & 0xFFFF);
    store(v2, inEveryPlane(((v0 >> 8) & 0xFF)), -1L);
    int v3 = v1;
    store(v3, inEveryPlane((v0 & 0xFF)), -1L);
  }

  private void instruction369(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    long w0 = load(v0);
    long v1 = add(w0, a, carry);
    long v2 = v1;
    long v3 = borrows(v1, w0, a);
    long v4 = v3;
    a = v2;
    carry = v4;
  }

  private void instruction370(int pc) {
    int v0 = sp();
    long w0 = load(v0);
    int v1 = ((sp() + 1) & 0xFFFF);
    long w1 = load(v1);
    long v2 = w1;
    long v3 = w0;
    d = v2;
    e = v3;
  }

  private void instruction371(int pc) {
    long v0 = sub(carry, EVERY_PLANE, 0L);
    int v1 = (pc + 3);
    int v2 = ((sp() - 2) & 0xFFFF);
    int v3 = ((v2 + 1) & 0xFFFF);
    store(v3, inEveryPlane(((v1 >> 8) & 0xFF)), v0);
    int v4 = v2;
    store(v4, inEveryPlane((v1 & 0xFF)), v0);
  }

  private void instruction372(int pc) {
    int v0 = ((sp() - 2) & 0xFFFF);
    int v1 = ((v0 + 1) & 0xFFFF);
    store(v1, d, -1L);
    int v2 = v0;
    store(v2, e, -1L);
  }

  private void instruction373(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    long w0 = load(v0);
    long v1 = sub(a, w0, 0L);
    long v2 = v1;
    long v3 = borrows(a, w0, v1);
    long v4 = v3;
    a = v2;
    carry = v4;
  }

  private void instruction374(int pc) {
    long v0 = bx;
    long v1 = cx;
    long v2 = dx;
    long v3 = ex;
    long v4 = hx;
    long v5 = lx;
    long v6 = b;
    long v7 = c;
    long v8 = d;
    long v9 = e;
    long v10 = h;
    long v11 = l;
    b = v0;
    c = v1;
    d = v2;
    e = v3;
    h = v4;
    l = v5;
    bx = v6;
    cx = v7;
    dx = v8;
    ex = v9;
    hx = v10;
    lx = v11;
  }

  private void instruction375(int pc) {
    portRead = true;
    long v0 = inEveryPlane(0xFF);
    a = v0;
  }

  private void instruction376(int pc) {
    long v0 = sub(carry, carry, carry);
    int v1 = (pc + 3);
    int v2 = ((sp() - 2) & 0xFFFF);
    int v3 = ((v2 + 1) & 0xFFFF);
    store(v3, inEveryPlane(((v1 >> 8) & 0xFF)), v0);
    int v4 = v2;
    store(v4, inEveryPlane((v1 & 0xFF)), v0);
  }

  private void instruction377(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    long v3 = w1;
    long v4 = w0;
    b = v3;
    c = v4;
  }

  private void instruction378(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = w0;
    b = v1;
  }

  private void instruction379(int pc) {
    int v0 = (((int) ixh & 0xFF) << 8);
    int v1 = ((v0 | ((int) ixl & 0xFF)) + ((((int) b & 0xFF) << 8) | ((int) c & 0xFF)));
    int v2 = (((int) (ixh >>> 8) & 0xFF) << 8);
    int v3 = ((v2 | ((int) (ixl >>> 8) & 0xFF)) + ((((int) (b >>> 8) & 0xFF) << 8) | ((int) (c >>> 8) & 0xFF)));
    int v4 = (((int) (ixh >>> 16) & 0xFF) << 8);
    int v5 = ((v4 | ((int) (ixl >>> 16) & 0xFF)) + ((((int) (b >>> 16) & 0xFF) << 8) | ((int) (c >>> 16) & 0xFF)));
    int v6 = (((int) (ixh >>> 24) & 0xFF) << 8);
    int v7 = ((v6 | ((int) (ixl >>> 24) & 0xFF)) + ((((int) (b >>> 24) & 0xFF) << 8) | ((int) (c >>> 24) & 0xFF)));
    int v8 = (((int) (ixh >>> 32) & 0xFF) << 8);
    int v9 = ((v8 | ((int) (ixl >>> 32) & 0xFF)) + ((((int) (b >>> 32) & 0xFF) << 8) | ((int) (c >>> 32) & 0xFF)));
    int v10 = (((int) (ixh >>> 40) & 0xFF) << 8);
    int v11 = ((v10 | ((int) (ixl >>> 40) & 0xFF)) + ((((int) (b >>> 40) & 0xFF) << 8) | ((int) (c >>> 40) & 0xFF)));
    int v12 = (((int) (ixh >>> 48) & 0xFF) << 8);
    int v13 = ((v12 | ((int) (ixl >>> 48) & 0xFF)) + ((((int) (b >>> 48) & 0xFF) << 8) | ((int) (c >>> 48) & 0xFF)));
    int v14 = (((int) (ixh >>> 56) & 0xFF) << 8);
    int v15 = ((v14 | ((int) (ixl >>> 56) & 0xFF)) + ((((int) (b >>> 56) & 0xFF) << 8) | ((int) (c >>> 56) & 0xFF)));
    long v16 = (long) ((((((((v0 & 0x800) >> 4) | (v1 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0))
        | (long) ((((((((v2 & 0x800) >> 4) | (v3 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 8
        | (long) ((((((((v4 & 0x800) >> 4) | (v5 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 16
        | (long) ((((((((v6 & 0x800) >> 4) | (v7 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 24
        | (long) ((((((((v8 & 0x800) >> 4) | (v9 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 32
        | (long) ((((((((v10 & 0x800) >> 4) | (v11 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 40
        | (long) ((((((((v12 & 0x800) >> 4) | (v13 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 48
        | (long) ((((((((v14 & 0x800) >> 4) | (v15 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 56;
    long v17 = v16;
    long v18 = (long) (((v1 >> 8) & 0xFF))
        | (long) (((v3 >> 8) & 0xFF)) << 8
        | (long) (((v5 >> 8) & 0xFF)) << 16
        | (long) (((v7 >> 8) & 0xFF)) << 24
        | (long) (((v9 >> 8) & 0xFF)) << 32
        | (long) (((v11 >> 8) & 0xFF)) << 40
        | (long) (((v13 >> 8) & 0xFF)) << 48
        | (long) (((v15 >> 8) & 0xFF)) << 56;
    long v19 = v18;
    long v20 = (long) ((v1 & 0xFF))
        | (long) ((v3 & 0xFF)) << 8
        | (long) ((v5 & 0xFF)) << 16
        | (long) ((v7 & 0xFF)) << 24
        | (long) ((v9 & 0xFF)) << 32
        | (long) ((v11 & 0xFF)) << 40
        | (long) ((v13 & 0xFF)) << 48
        | (long) ((v15 & 0xFF)) << 56;
    long v21 = v20;
    carry = v17;
    ixh = v19;
    ixl = v21;
  }

  private void instruction380(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = w0;
    c = v1;
  }

  private void instruction381(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    long v3 = w1;
    long v4 = w0;
    d = v3;
    e = v4;
  }

  private void instruction382(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = w0;
    d = v1;
  }

  private void instruction383(int pc) {
    int v0 = (((int) ixh & 0xFF) << 8);
    int v1 = ((v0 | ((int) ixl & 0xFF)) + ((((int) d & 0xFF) << 8) | ((int) e & 0xFF)));
    int v2 = (((int) (ixh >>> 8) & 0xFF) << 8);
    int v3 = ((v2 | ((int) (ixl >>> 8) & 0xFF)) + ((((int) (d >>> 8) & 0xFF) << 8) | ((int) (e >>> 8) & 0xFF)));
    int v4 = (((int) (ixh >>> 16) & 0xFF) << 8);
    int v5 = ((v4 | ((int) (ixl >>> 16) & 0xFF)) + ((((int) (d >>> 16) & 0xFF) << 8) | ((int) (e >>> 16) & 0xFF)));
    int v6 = (((int) (ixh >>> 24) & 0xFF) << 8);
    int v7 = ((v6 | ((int) (ixl >>> 24) & 0xFF)) + ((((int) (d >>> 24) & 0xFF) << 8) | ((int) (e >>> 24) & 0xFF)));
    int v8 = (((int) (ixh >>> 32) & 0xFF) << 8);
    int v9 = ((v8 | ((int) (ixl >>> 32) & 0xFF)) + ((((int) (d >>> 32) & 0xFF) << 8) | ((int) (e >>> 32) & 0xFF)));
    int v10 = (((int) (ixh >>> 40) & 0xFF) << 8);
    int v11 = ((v10 | ((int) (ixl >>> 40) & 0xFF)) + ((((int) (d >>> 40) & 0xFF) << 8) | ((int) (e >>> 40) & 0xFF)));
    int v12 = (((int) (ixh >>> 48) & 0xFF) << 8);
    int v13 = ((v12 | ((int) (ixl >>> 48) & 0xFF)) + ((((int) (d >>> 48) & 0xFF) << 8) | ((int) (e >>> 48) & 0xFF)));
    int v14 = (((int) (ixh >>> 56) & 0xFF) << 8);
    int v15 = ((v14 | ((int) (ixl >>> 56) & 0xFF)) + ((((int) (d >>> 56) & 0xFF) << 8) | ((int) (e >>> 56) & 0xFF)));
    long v16 = (long) ((((((((v0 & 0x800) >> 4) | (v1 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0))
        | (long) ((((((((v2 & 0x800) >> 4) | (v3 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 8
        | (long) ((((((((v4 & 0x800) >> 4) | (v5 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 16
        | (long) ((((((((v6 & 0x800) >> 4) | (v7 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 24
        | (long) ((((((((v8 & 0x800) >> 4) | (v9 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 32
        | (long) ((((((((v10 & 0x800) >> 4) | (v11 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 40
        | (long) ((((((((v12 & 0x800) >> 4) | (v13 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 48
        | (long) ((((((((v14 & 0x800) >> 4) | (v15 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 56;
    long v17 = v16;
    long v18 = (long) (((v1 >> 8) & 0xFF))
        | (long) (((v3 >> 8) & 0xFF)) << 8
        | (long) (((v5 >> 8) & 0xFF)) << 16
        | (long) (((v7 >> 8) & 0xFF)) << 24
        | (long) (((v9 >> 8) & 0xFF)) << 32
        | (long) (((v11 >> 8) & 0xFF)) << 40
        | (long) (((v13 >> 8) & 0xFF)) << 48
        | (long) (((v15 >> 8) & 0xFF)) << 56;
    long v19 = v18;
    long v20 = (long) ((v1 & 0xFF))
        | (long) ((v3 & 0xFF)) << 8
        | (long) ((v5 & 0xFF)) << 16
        | (long) ((v7 & 0xFF)) << 24
        | (long) ((v9 & 0xFF)) << 32
        | (long) ((v11 & 0xFF)) << 40
        | (long) ((v13 & 0xFF)) << 48
        | (long) ((v15 & 0xFF)) << 56;
    long v21 = v20;
    carry = v17;
    ixh = v19;
    ixl = v21;
  }

  private void instruction384(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = w0;
    e = v1;
  }

  private void instruction385(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    long v3 = w1;
    long v4 = w0;
    ixh = v3;
    ixl = v4;
  }

  private void instruction386(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v4 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
      at3 = v4;
    } else {
      at3 = at(w1, w0);
    }
    store(at3, ixl, -1L);
    int at5;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v6 = ((int) w1 & 0xFF);
      int v7 = ((int) w0 & 0xFF);
      int v8 = ((v6 << 8) | v7);
      at5 = ((v8 + 1) & 0xFFFF);
    } else {
      int v9 = pc;
      int v10 = v9;
      long high11 = 0, low11 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v12 = ((int) (w1 >>> k) & 0xFF);
        int v13 = ((int) (w0 >>> k) & 0xFF);
        int v14 = ((v12 << 8) | v13);
        int v15 = ((v14 + 1) & 0xFFFF);
        high11 |= (long) (v15 >> 8 & 0xFF) << k;
        low11 |= (long) (v15 & 0xFF) << k;
      }
      at5 = at(high11, low11);
    }
    store(at5, ixh, -1L);
  }

  private void instruction387(int pc) {
    int v0 = (((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF)) + 1);
    int v1 = (((((int) (ixh >>> 8) & 0xFF) << 8) | ((int) (ixl >>> 8) & 0xFF)) + 1);
    int v2 = (((((int) (ixh >>> 16) & 0xFF) << 8) | ((int) (ixl >>> 16) & 0xFF)) + 1);
    int v3 = (((((int) (ixh >>> 24) & 0xFF) << 8) | ((int) (ixl >>> 24) & 0xFF)) + 1);
    int v4 = (((((int) (ixh >>> 32) & 0xFF) << 8) | ((int) (ixl >>> 32) & 0xFF)) + 1);
    int v5 = (((((int) (ixh >>> 40) & 0xFF) << 8) | ((int) (ixl >>> 40) & 0xFF)) + 1);
    int v6 = (((((int) (ixh >>> 48) & 0xFF) << 8) | ((int) (ixl >>> 48) & 0xFF)) + 1);
    int v7 = (((((int) (ixh >>> 56) & 0xFF) << 8) | ((int) (ixl >>> 56) & 0xFF)) + 1);
    long v8 = (long) (((v0 >> 8) & 0xFF))
        | (long) (((v1 >> 8) & 0xFF)) << 8
        | (long) (((v2 >> 8) & 0xFF)) << 16
        | (long) (((v3 >> 8) & 0xFF)) << 24
        | (long) (((v4 >> 8) & 0xFF)) << 32
        | (long) (((v5 >> 8) & 0xFF)) << 40
        | (long) (((v6 >> 8) & 0xFF)) << 48
        | (long) (((v7 >> 8) & 0xFF)) << 56;
    long v9 = v8;
    long v10 = add(EVERY_PLANE, ixl, 0L);
    long v11 = v10;
    ixh = v9;
    ixl = v11;
  }

  private void instruction388(int pc) {
    long v0 = add(EVERY_PLANE, ixh, 0L);
    long v1 = v0;
    ixh = v1;
  }

  private void instruction389(int pc) {
    long v0 = sub(ixh, EVERY_PLANE, 0L);
    long v1 = v0;
    ixh = v1;
  }

  private void instruction390(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = w0;
    ixh = v1;
  }

  private void instruction391(int pc) {
    long v0 = borrows(ixh, ixh, ixh);
    long v1 = v0;
    long v2 = borrows(v0, ixl, v0);
    long v3 = add(ixh, ixh, v2);
    long v4 = v3;
    long v5 = add(ixl, ixl, 0L);
    long v6 = v5;
    carry = v1;
    ixh = v4;
    ixl = v6;
  }

  private void instruction392(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v4 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
      at3 = v4;
    } else {
      at3 = at(w1, w0);
    }
    long w2 = load(at3);
    int at5;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v6 = ((int) w1 & 0xFF);
      int v7 = ((int) w0 & 0xFF);
      int v8 = ((v6 << 8) | v7);
      at5 = ((v8 + 1) & 0xFFFF);
    } else {
      int v9 = pc;
      int v10 = v9;
      long high11 = 0, low11 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v12 = ((int) (w1 >>> k) & 0xFF);
        int v13 = ((int) (w0 >>> k) & 0xFF);
        int v14 = ((v12 << 8) | v13);
        int v15 = ((v14 + 1) & 0xFFFF);
        high11 |= (long) (v15 >> 8 & 0xFF) << k;
        low11 |= (long) (v15 & 0xFF) << k;
      }
      at5 = at(high11, low11);
    }
    long w3 = load(at5);
    long v16 = w3;
    long v17 = w2;
    ixh = v16;
    ixl = v17;
  }

  private void instruction393(int pc) {
    int v0 = (((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF)) - 1);
    int v1 = (((((int) (ixh >>> 8) & 0xFF) << 8) | ((int) (ixl >>> 8) & 0xFF)) - 1);
    int v2 = (((((int) (ixh >>> 16) & 0xFF) << 8) | ((int) (ixl >>> 16) & 0xFF)) - 1);
    int v3 = (((((int) (ixh >>> 24) & 0xFF) << 8) | ((int) (ixl >>> 24) & 0xFF)) - 1);
    int v4 = (((((int) (ixh >>> 32) & 0xFF) << 8) | ((int) (ixl >>> 32) & 0xFF)) - 1);
    int v5 = (((((int) (ixh >>> 40) & 0xFF) << 8) | ((int) (ixl >>> 40) & 0xFF)) - 1);
    int v6 = (((((int) (ixh >>> 48) & 0xFF) << 8) | ((int) (ixl >>> 48) & 0xFF)) - 1);
    int v7 = (((((int) (ixh >>> 56) & 0xFF) << 8) | ((int) (ixl >>> 56) & 0xFF)) - 1);
    long v8 = (long) (((v0 >> 8) & 0xFF))
        | (long) (((v1 >> 8) & 0xFF)) << 8
        | (long) (((v2 >> 8) & 0xFF)) << 16
        | (long) (((v3 >> 8) & 0xFF)) << 24
        | (long) (((v4 >> 8) & 0xFF)) << 32
        | (long) (((v5 >> 8) & 0xFF)) << 40
        | (long) (((v6 >> 8) & 0xFF)) << 48
        | (long) (((v7 >> 8) & 0xFF)) << 56;
    long v9 = v8;
    long v10 = sub(ixl, EVERY_PLANE, 0L);
    long v11 = v10;
    ixh = v9;
    ixl = v11;
  }

  private void instruction394(int pc) {
    long v0 = add(EVERY_PLANE, ixl, 0L);
    long v1 = v0;
    ixl = v1;
  }

  private void instruction395(int pc) {
    long v0 = sub(ixl, EVERY_PLANE, 0L);
    long v1 = v0;
    ixl = v1;
  }

  private void instruction396(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = w0;
    ixl = v1;
  }

  private void instruction397(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      at3 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
    } else {
      at3 = at(w1, w0);
    }
    store(at3, a, -1L);
  }

  private void instruction398(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(EVERY_PLANE, w1, 0L);
    store(at1, v12, -1L);
  }

  private void instruction399(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = sub(w1, EVERY_PLANE, 0L);
    store(at1, v12, -1L);
  }

  private void instruction400(int pc) {
    int v0 = ((pc + 3) & 0xFFFF);
    long w0 = load(v0);
    int v1 = ((pc + 2) & 0xFFFF);
    long w1 = load(v1);
    int at2;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w1 == inEveryPlane((int) w1)) {
      int v3 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at2 = (((((v3 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v3) + ((((int) w1 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w1 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high8 |= (long) (v10 >> 8 & 0xFF) << k;
        low8 |= (long) (v10 & 0xFF) << k;
      }
      at2 = at(high8, low8);
    }
    store(at2, w0, -1L);
  }

  private void instruction401(int pc) {
    int v0 = (((int) ixh & 0xFF) << 8);
    int v1 = ((v0 | ((int) ixl & 0xFF)) + sp());
    int v2 = (((int) (ixh >>> 8) & 0xFF) << 8);
    int v3 = ((v2 | ((int) (ixl >>> 8) & 0xFF)) + sp());
    int v4 = (((int) (ixh >>> 16) & 0xFF) << 8);
    int v5 = ((v4 | ((int) (ixl >>> 16) & 0xFF)) + sp());
    int v6 = (((int) (ixh >>> 24) & 0xFF) << 8);
    int v7 = ((v6 | ((int) (ixl >>> 24) & 0xFF)) + sp());
    int v8 = (((int) (ixh >>> 32) & 0xFF) << 8);
    int v9 = ((v8 | ((int) (ixl >>> 32) & 0xFF)) + sp());
    int v10 = (((int) (ixh >>> 40) & 0xFF) << 8);
    int v11 = ((v10 | ((int) (ixl >>> 40) & 0xFF)) + sp());
    int v12 = (((int) (ixh >>> 48) & 0xFF) << 8);
    int v13 = ((v12 | ((int) (ixl >>> 48) & 0xFF)) + sp());
    int v14 = (((int) (ixh >>> 56) & 0xFF) << 8);
    int v15 = ((v14 | ((int) (ixl >>> 56) & 0xFF)) + sp());
    long v16 = (long) ((((((((v0 & 0x800) >> 4) | (v1 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0))
        | (long) ((((((((v2 & 0x800) >> 4) | (v3 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 8
        | (long) ((((((((v4 & 0x800) >> 4) | (v5 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 16
        | (long) ((((((((v6 & 0x800) >> 4) | (v7 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 24
        | (long) ((((((((v8 & 0x800) >> 4) | (v9 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 32
        | (long) ((((((((v10 & 0x800) >> 4) | (v11 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 40
        | (long) ((((((((v12 & 0x800) >> 4) | (v13 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 48
        | (long) ((((((((v14 & 0x800) >> 4) | (v15 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 56;
    long v17 = v16;
    long v18 = (long) (((v1 >> 8) & 0xFF))
        | (long) (((v3 >> 8) & 0xFF)) << 8
        | (long) (((v5 >> 8) & 0xFF)) << 16
        | (long) (((v7 >> 8) & 0xFF)) << 24
        | (long) (((v9 >> 8) & 0xFF)) << 32
        | (long) (((v11 >> 8) & 0xFF)) << 40
        | (long) (((v13 >> 8) & 0xFF)) << 48
        | (long) (((v15 >> 8) & 0xFF)) << 56;
    long v19 = v18;
    long v20 = (long) ((v1 & 0xFF))
        | (long) ((v3 & 0xFF)) << 8
        | (long) ((v5 & 0xFF)) << 16
        | (long) ((v7 & 0xFF)) << 24
        | (long) ((v9 & 0xFF)) << 32
        | (long) ((v11 & 0xFF)) << 40
        | (long) ((v13 & 0xFF)) << 48
        | (long) ((v15 & 0xFF)) << 56;
    long v21 = v20;
    carry = v17;
    ixh = v19;
    ixl = v21;
  }

  private void instruction402(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      at3 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
    } else {
      at3 = at(w1, w0);
    }
    long w2 = load(at3);
    long v4 = w2;
    a = v4;
  }

  private void instruction403(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = w0;
    a = v1;
  }

  private void instruction404(int pc) {
    long v0 = ixh;
    b = v0;
  }

  private void instruction405(int pc) {
    long v0 = ixl;
    b = v0;
  }

  private void instruction406(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = w1;
    b = v10;
  }

  private void instruction407(int pc) {
    long v0 = ixh;
    c = v0;
  }

  private void instruction408(int pc) {
    long v0 = ixl;
    c = v0;
  }

  private void instruction409(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = w1;
    c = v10;
  }

  private void instruction410(int pc) {
    long v0 = ixh;
    d = v0;
  }

  private void instruction411(int pc) {
    long v0 = ixl;
    d = v0;
  }

  private void instruction412(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = w1;
    d = v10;
  }

  private void instruction413(int pc) {
    long v0 = ixh;
    e = v0;
  }

  private void instruction414(int pc) {
    long v0 = ixl;
    e = v0;
  }

  private void instruction415(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = w1;
    e = v10;
  }

  private void instruction416(int pc) {
    long v0 = b;
    ixh = v0;
  }

  private void instruction417(int pc) {
    long v0 = c;
    ixh = v0;
  }

  private void instruction418(int pc) {
    long v0 = d;
    ixh = v0;
  }

  private void instruction419(int pc) {
    long v0 = e;
    ixh = v0;
  }

  private void instruction420(int pc) {
    long v0 = ixl;
    ixh = v0;
  }

  private void instruction421(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = w1;
    h = v10;
  }

  private void instruction422(int pc) {
    long v0 = a;
    ixh = v0;
  }

  private void instruction423(int pc) {
    long v0 = b;
    ixl = v0;
  }

  private void instruction424(int pc) {
    long v0 = c;
    ixl = v0;
  }

  private void instruction425(int pc) {
    long v0 = d;
    ixl = v0;
  }

  private void instruction426(int pc) {
    long v0 = e;
    ixl = v0;
  }

  private void instruction427(int pc) {
    long v0 = ixh;
    ixl = v0;
  }

  private void instruction428(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = w1;
    l = v10;
  }

  private void instruction429(int pc) {
    long v0 = a;
    ixl = v0;
  }

  private void instruction430(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    store(at1, b, -1L);
  }

  private void instruction431(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    store(at1, c, -1L);
  }

  private void instruction432(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    store(at1, d, -1L);
  }

  private void instruction433(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    store(at1, e, -1L);
  }

  private void instruction434(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    store(at1, h, -1L);
  }

  private void instruction435(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    store(at1, l, -1L);
  }

  private void instruction436(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    store(at1, a, -1L);
  }

  private void instruction437(int pc) {
    long v0 = ixh;
    a = v0;
  }

  private void instruction438(int pc) {
    long v0 = ixl;
    a = v0;
  }

  private void instruction439(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = w1;
    a = v10;
  }

  private void instruction440(int pc) {
    int v0 = ((((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF)) >> 8) + ((int) a & 0xFF));
    int v1 = ((((((int) (ixh >>> 8) & 0xFF) << 8) | ((int) (ixl >>> 8) & 0xFF)) >> 8) + ((int) (a >>> 8) & 0xFF));
    int v2 = ((((((int) (ixh >>> 16) & 0xFF) << 8) | ((int) (ixl >>> 16) & 0xFF)) >> 8) + ((int) (a >>> 16) & 0xFF));
    int v3 = ((((((int) (ixh >>> 24) & 0xFF) << 8) | ((int) (ixl >>> 24) & 0xFF)) >> 8) + ((int) (a >>> 24) & 0xFF));
    int v4 = ((((((int) (ixh >>> 32) & 0xFF) << 8) | ((int) (ixl >>> 32) & 0xFF)) >> 8) + ((int) (a >>> 32) & 0xFF));
    int v5 = ((((((int) (ixh >>> 40) & 0xFF) << 8) | ((int) (ixl >>> 40) & 0xFF)) >> 8) + ((int) (a >>> 40) & 0xFF));
    int v6 = ((((((int) (ixh >>> 48) & 0xFF) << 8) | ((int) (ixl >>> 48) & 0xFF)) >> 8) + ((int) (a >>> 48) & 0xFF));
    int v7 = ((((((int) (ixh >>> 56) & 0xFF) << 8) | ((int) (ixl >>> 56) & 0xFF)) >> 8) + ((int) (a >>> 56) & 0xFF));
    long v8 = (long) ((v0 & 0xFF))
        | (long) ((v1 & 0xFF)) << 8
        | (long) ((v2 & 0xFF)) << 16
        | (long) ((v3 & 0xFF)) << 24
        | (long) ((v4 & 0xFF)) << 32
        | (long) ((v5 & 0xFF)) << 40
        | (long) ((v6 & 0xFF)) << 48
        | (long) ((v7 & 0xFF)) << 56;
    long v9 = v8;
    long v10 = (long) ((((v0 & 0x100) != 0) ? 1 : 0))
        | (long) ((((v1 & 0x100) != 0) ? 1 : 0)) << 8
        | (long) ((((v2 & 0x100) != 0) ? 1 : 0)) << 16
        | (long) ((((v3 & 0x100) != 0) ? 1 : 0)) << 24
        | (long) ((((v4 & 0x100) != 0) ? 1 : 0)) << 32
        | (long) ((((v5 & 0x100) != 0) ? 1 : 0)) << 40
        | (long) ((((v6 & 0x100) != 0) ? 1 : 0)) << 48
        | (long) ((((v7 & 0x100) != 0) ? 1 : 0)) << 56;
    long v11 = v10;
    a = v9;
    carry = v11;
  }

  private void instruction441(int pc) {
    long v0 = add(a, ixl, 0L);
    long v1 = v0;
    long v2 = borrows(v0, a, ixl);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction442(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = add(a, w1, 0L);
    long v11 = v10;
    long v12 = borrows(v10, a, w1);
    long v13 = v12;
    a = v11;
    carry = v13;
  }

  private void instruction443(int pc) {
    int v0 = ((((int) a & 0xFF) + (((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF)) >> 8)) + ((int) carry & 0xFF));
    int v1 = ((((int) (a >>> 8) & 0xFF) + (((((int) (ixh >>> 8) & 0xFF) << 8) | ((int) (ixl >>> 8) & 0xFF)) >> 8)) + ((int) (carry >>> 8) & 0xFF));
    int v2 = ((((int) (a >>> 16) & 0xFF) + (((((int) (ixh >>> 16) & 0xFF) << 8) | ((int) (ixl >>> 16) & 0xFF)) >> 8)) + ((int) (carry >>> 16) & 0xFF));
    int v3 = ((((int) (a >>> 24) & 0xFF) + (((((int) (ixh >>> 24) & 0xFF) << 8) | ((int) (ixl >>> 24) & 0xFF)) >> 8)) + ((int) (carry >>> 24) & 0xFF));
    int v4 = ((((int) (a >>> 32) & 0xFF) + (((((int) (ixh >>> 32) & 0xFF) << 8) | ((int) (ixl >>> 32) & 0xFF)) >> 8)) + ((int) (carry >>> 32) & 0xFF));
    int v5 = ((((int) (a >>> 40) & 0xFF) + (((((int) (ixh >>> 40) & 0xFF) << 8) | ((int) (ixl >>> 40) & 0xFF)) >> 8)) + ((int) (carry >>> 40) & 0xFF));
    int v6 = ((((int) (a >>> 48) & 0xFF) + (((((int) (ixh >>> 48) & 0xFF) << 8) | ((int) (ixl >>> 48) & 0xFF)) >> 8)) + ((int) (carry >>> 48) & 0xFF));
    int v7 = ((((int) (a >>> 56) & 0xFF) + (((((int) (ixh >>> 56) & 0xFF) << 8) | ((int) (ixl >>> 56) & 0xFF)) >> 8)) + ((int) (carry >>> 56) & 0xFF));
    long v8 = (long) ((v0 & 0xFF))
        | (long) ((v1 & 0xFF)) << 8
        | (long) ((v2 & 0xFF)) << 16
        | (long) ((v3 & 0xFF)) << 24
        | (long) ((v4 & 0xFF)) << 32
        | (long) ((v5 & 0xFF)) << 40
        | (long) ((v6 & 0xFF)) << 48
        | (long) ((v7 & 0xFF)) << 56;
    long v9 = v8;
    long v10 = (long) ((((v0 & 0x100) != 0) ? 1 : 0))
        | (long) ((((v1 & 0x100) != 0) ? 1 : 0)) << 8
        | (long) ((((v2 & 0x100) != 0) ? 1 : 0)) << 16
        | (long) ((((v3 & 0x100) != 0) ? 1 : 0)) << 24
        | (long) ((((v4 & 0x100) != 0) ? 1 : 0)) << 32
        | (long) ((((v5 & 0x100) != 0) ? 1 : 0)) << 40
        | (long) ((((v6 & 0x100) != 0) ? 1 : 0)) << 48
        | (long) ((((v7 & 0x100) != 0) ? 1 : 0)) << 56;
    long v11 = v10;
    a = v9;
    carry = v11;
  }

  private void instruction444(int pc) {
    long v0 = add(ixl, a, carry);
    long v1 = v0;
    long v2 = borrows(v0, ixl, a);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction445(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = add(w1, a, carry);
    long v11 = v10;
    long v12 = borrows(v10, w1, a);
    long v13 = v12;
    a = v11;
    carry = v13;
  }

  private void instruction446(int pc) {
    int v0 = (((int) a & 0xFF) - (((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF)) >> 8));
    int v1 = (((int) (a >>> 8) & 0xFF) - (((((int) (ixh >>> 8) & 0xFF) << 8) | ((int) (ixl >>> 8) & 0xFF)) >> 8));
    int v2 = (((int) (a >>> 16) & 0xFF) - (((((int) (ixh >>> 16) & 0xFF) << 8) | ((int) (ixl >>> 16) & 0xFF)) >> 8));
    int v3 = (((int) (a >>> 24) & 0xFF) - (((((int) (ixh >>> 24) & 0xFF) << 8) | ((int) (ixl >>> 24) & 0xFF)) >> 8));
    int v4 = (((int) (a >>> 32) & 0xFF) - (((((int) (ixh >>> 32) & 0xFF) << 8) | ((int) (ixl >>> 32) & 0xFF)) >> 8));
    int v5 = (((int) (a >>> 40) & 0xFF) - (((((int) (ixh >>> 40) & 0xFF) << 8) | ((int) (ixl >>> 40) & 0xFF)) >> 8));
    int v6 = (((int) (a >>> 48) & 0xFF) - (((((int) (ixh >>> 48) & 0xFF) << 8) | ((int) (ixl >>> 48) & 0xFF)) >> 8));
    int v7 = (((int) (a >>> 56) & 0xFF) - (((((int) (ixh >>> 56) & 0xFF) << 8) | ((int) (ixl >>> 56) & 0xFF)) >> 8));
    long v8 = (long) ((v0 & 0xFF))
        | (long) ((v1 & 0xFF)) << 8
        | (long) ((v2 & 0xFF)) << 16
        | (long) ((v3 & 0xFF)) << 24
        | (long) ((v4 & 0xFF)) << 32
        | (long) ((v5 & 0xFF)) << 40
        | (long) ((v6 & 0xFF)) << 48
        | (long) ((v7 & 0xFF)) << 56;
    long v9 = v8;
    long v10 = (long) ((((v0 & 0x100) != 0) ? 1 : 0))
        | (long) ((((v1 & 0x100) != 0) ? 1 : 0)) << 8
        | (long) ((((v2 & 0x100) != 0) ? 1 : 0)) << 16
        | (long) ((((v3 & 0x100) != 0) ? 1 : 0)) << 24
        | (long) ((((v4 & 0x100) != 0) ? 1 : 0)) << 32
        | (long) ((((v5 & 0x100) != 0) ? 1 : 0)) << 40
        | (long) ((((v6 & 0x100) != 0) ? 1 : 0)) << 48
        | (long) ((((v7 & 0x100) != 0) ? 1 : 0)) << 56;
    long v11 = v10;
    a = v9;
    carry = v11;
  }

  private void instruction447(int pc) {
    long v0 = sub(a, ixl, 0L);
    long v1 = v0;
    long v2 = borrows(a, ixl, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction448(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = sub(a, w1, 0L);
    long v11 = v10;
    long v12 = borrows(a, w1, v10);
    long v13 = v12;
    a = v11;
    carry = v13;
  }

  private void instruction449(int pc) {
    int v0 = ((((int) a & 0xFF) - (((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF)) >> 8)) - ((int) carry & 0xFF));
    int v1 = ((((int) (a >>> 8) & 0xFF) - (((((int) (ixh >>> 8) & 0xFF) << 8) | ((int) (ixl >>> 8) & 0xFF)) >> 8)) - ((int) (carry >>> 8) & 0xFF));
    int v2 = ((((int) (a >>> 16) & 0xFF) - (((((int) (ixh >>> 16) & 0xFF) << 8) | ((int) (ixl >>> 16) & 0xFF)) >> 8)) - ((int) (carry >>> 16) & 0xFF));
    int v3 = ((((int) (a >>> 24) & 0xFF) - (((((int) (ixh >>> 24) & 0xFF) << 8) | ((int) (ixl >>> 24) & 0xFF)) >> 8)) - ((int) (carry >>> 24) & 0xFF));
    int v4 = ((((int) (a >>> 32) & 0xFF) - (((((int) (ixh >>> 32) & 0xFF) << 8) | ((int) (ixl >>> 32) & 0xFF)) >> 8)) - ((int) (carry >>> 32) & 0xFF));
    int v5 = ((((int) (a >>> 40) & 0xFF) - (((((int) (ixh >>> 40) & 0xFF) << 8) | ((int) (ixl >>> 40) & 0xFF)) >> 8)) - ((int) (carry >>> 40) & 0xFF));
    int v6 = ((((int) (a >>> 48) & 0xFF) - (((((int) (ixh >>> 48) & 0xFF) << 8) | ((int) (ixl >>> 48) & 0xFF)) >> 8)) - ((int) (carry >>> 48) & 0xFF));
    int v7 = ((((int) (a >>> 56) & 0xFF) - (((((int) (ixh >>> 56) & 0xFF) << 8) | ((int) (ixl >>> 56) & 0xFF)) >> 8)) - ((int) (carry >>> 56) & 0xFF));
    long v8 = (long) ((v0 & 0xFF))
        | (long) ((v1 & 0xFF)) << 8
        | (long) ((v2 & 0xFF)) << 16
        | (long) ((v3 & 0xFF)) << 24
        | (long) ((v4 & 0xFF)) << 32
        | (long) ((v5 & 0xFF)) << 40
        | (long) ((v6 & 0xFF)) << 48
        | (long) ((v7 & 0xFF)) << 56;
    long v9 = v8;
    long v10 = (long) ((((v0 & 0x100) != 0) ? 1 : 0))
        | (long) ((((v1 & 0x100) != 0) ? 1 : 0)) << 8
        | (long) ((((v2 & 0x100) != 0) ? 1 : 0)) << 16
        | (long) ((((v3 & 0x100) != 0) ? 1 : 0)) << 24
        | (long) ((((v4 & 0x100) != 0) ? 1 : 0)) << 32
        | (long) ((((v5 & 0x100) != 0) ? 1 : 0)) << 40
        | (long) ((((v6 & 0x100) != 0) ? 1 : 0)) << 48
        | (long) ((((v7 & 0x100) != 0) ? 1 : 0)) << 56;
    long v11 = v10;
    a = v9;
    carry = v11;
  }

  private void instruction450(int pc) {
    long v0 = sub(a, ixl, carry);
    long v1 = v0;
    long v2 = borrows(a, ixl, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction451(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = sub(a, w1, carry);
    long v11 = v10;
    long v12 = borrows(a, w1, v10);
    long v13 = v12;
    a = v11;
    carry = v13;
  }

  private void instruction452(int pc) {
    long v0 = (ixh & a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction453(int pc) {
    long v0 = (ixl & a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction454(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = (w1 & a);
    long v11 = inEveryPlane(0);
    a = v10;
    carry = v11;
  }

  private void instruction455(int pc) {
    long v0 = (ixh ^ a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction456(int pc) {
    long v0 = (ixl ^ a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction457(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = (w1 ^ a);
    long v11 = inEveryPlane(0);
    a = v10;
    carry = v11;
  }

  private void instruction458(int pc) {
    long v0 = (ixh | a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction459(int pc) {
    long v0 = (ixl | a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction460(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = (w1 | a);
    long v11 = inEveryPlane(0);
    a = v10;
    carry = v11;
  }

  private void instruction461(int pc) {
    long v0 = (long) (((((((int) a & 0xFF) - (((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF)) >> 8)) & 0x100) != 0) ? 1 : 0))
        | (long) (((((((int) (a >>> 8) & 0xFF) - (((((int) (ixh >>> 8) & 0xFF) << 8) | ((int) (ixl >>> 8) & 0xFF)) >> 8)) & 0x100) != 0) ? 1 : 0)) << 8
        | (long) (((((((int) (a >>> 16) & 0xFF) - (((((int) (ixh >>> 16) & 0xFF) << 8) | ((int) (ixl >>> 16) & 0xFF)) >> 8)) & 0x100) != 0) ? 1 : 0)) << 16
        | (long) (((((((int) (a >>> 24) & 0xFF) - (((((int) (ixh >>> 24) & 0xFF) << 8) | ((int) (ixl >>> 24) & 0xFF)) >> 8)) & 0x100) != 0) ? 1 : 0)) << 24
        | (long) (((((((int) (a >>> 32) & 0xFF) - (((((int) (ixh >>> 32) & 0xFF) << 8) | ((int) (ixl >>> 32) & 0xFF)) >> 8)) & 0x100) != 0) ? 1 : 0)) << 32
        | (long) (((((((int) (a >>> 40) & 0xFF) - (((((int) (ixh >>> 40) & 0xFF) << 8) | ((int) (ixl >>> 40) & 0xFF)) >> 8)) & 0x100) != 0) ? 1 : 0)) << 40
        | (long) (((((((int) (a >>> 48) & 0xFF) - (((((int) (ixh >>> 48) & 0xFF) << 8) | ((int) (ixl >>> 48) & 0xFF)) >> 8)) & 0x100) != 0) ? 1 : 0)) << 48
        | (long) (((((((int) (a >>> 56) & 0xFF) - (((((int) (ixh >>> 56) & 0xFF) << 8) | ((int) (ixl >>> 56) & 0xFF)) >> 8)) & 0x100) != 0) ? 1 : 0)) << 56;
    long v1 = v0;
    carry = v1;
  }

  private void instruction462(int pc) {
    long v0 = sub(a, ixl, 0L);
    long v1 = borrows(a, ixl, v0);
    long v2 = v1;
    carry = v2;
  }

  private void instruction463(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      at1 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = ix();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = sub(a, w1, 0L);
    long v11 = borrows(a, w1, v10);
    long v12 = v11;
    carry = v12;
  }

  private void instruction464(int pc) {
    int v0 = (pc + 4);
    int v1 = ((sp() - 2) & 0xFFFF);
    int v2 = ((v1 + 1) & 0xFFFF);
    if (!(((machineF() & 0x40) == 0x40))) store(v2, inEveryPlane(((v0 >> 8) & 0xFF)), -1L);
    int v3 = v1;
    if (!(((machineF() & 0x40) == 0x40))) store(v3, inEveryPlane((v0 & 0xFF)), -1L);
  }

  private void instruction465(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = add(a, w0, 0L);
    long v2 = v1;
    long v3 = borrows(v1, a, w0);
    long v4 = v3;
    a = v2;
    carry = v4;
  }

  private void instruction466(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = add(w1, w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = borrows(v13, w1, v13);
    long v16 = v15;
    b = v14;
    carry = v16;
  }

  private void instruction467(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = add(w1, w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = borrows(v13, w1, v13);
    long v16 = v15;
    c = v14;
    carry = v16;
  }

  private void instruction468(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = add(w1, w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = borrows(v13, w1, v13);
    long v16 = v15;
    d = v14;
    carry = v16;
  }

  private void instruction469(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = add(w1, w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = borrows(v13, w1, v13);
    long v16 = v15;
    e = v14;
    carry = v16;
  }

  private void instruction470(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = add(w1, w1, v12);
    store(at1, v13, -1L);
    long v14 = borrows(v13, w1, v13);
    long v15 = v14;
    long v16 = v13;
    carry = v15;
    h = v16;
  }

  private void instruction471(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = add(w1, w1, v12);
    store(at1, v13, -1L);
    long v14 = borrows(v13, w1, v13);
    long v15 = v14;
    long v16 = v13;
    carry = v15;
    l = v16;
  }

  private void instruction472(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = add(w1, w1, v12);
    store(at1, v13, -1L);
    long v14 = borrows(v13, w1, v13);
    long v15 = v14;
    carry = v15;
  }

  private void instruction473(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = add(w1, w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = borrows(v13, w1, v13);
    long v16 = v15;
    a = v14;
    carry = v16;
  }

  private void instruction474(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = bottom(w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    b = v14;
    carry = v15;
  }

  private void instruction475(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = bottom(w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    c = v14;
    carry = v15;
  }

  private void instruction476(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = bottom(w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    d = v14;
    carry = v15;
  }

  private void instruction477(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = bottom(w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    e = v14;
    carry = v15;
  }

  private void instruction478(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = bottom(w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = (w1 & inEveryPlane(1));
    long v15 = v13;
    carry = v14;
    h = v15;
  }

  private void instruction479(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = bottom(w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = (w1 & inEveryPlane(1));
    long v15 = v13;
    carry = v14;
    l = v15;
  }

  private void instruction480(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = bottom(w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = (w1 & inEveryPlane(1));
    carry = v14;
  }

  private void instruction481(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = bottom(w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    a = v14;
    carry = v15;
  }

  private void instruction482(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    b = v13;
    carry = v17;
  }

  private void instruction483(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    c = v13;
    carry = v17;
  }

  private void instruction484(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    d = v13;
    carry = v17;
  }

  private void instruction485(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    e = v13;
    carry = v17;
  }

  private void instruction486(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, carry);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    long v17 = v12;
    carry = v16;
    h = v17;
  }

  private void instruction487(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, carry);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    long v17 = v12;
    carry = v16;
    l = v17;
  }

  private void instruction488(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, carry);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    carry = v16;
  }

  private void instruction489(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    a = v13;
    carry = v17;
  }

  private void instruction490(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    b = v13;
    carry = v14;
  }

  private void instruction491(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    c = v13;
    carry = v14;
  }

  private void instruction492(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    d = v13;
    carry = v14;
  }

  private void instruction493(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    e = v13;
    carry = v14;
  }

  private void instruction494(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, carry);
    store(at1, v12, -1L);
    long v13 = (w1 & inEveryPlane(1));
    long v14 = v12;
    carry = v13;
    h = v14;
  }

  private void instruction495(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, carry);
    store(at1, v12, -1L);
    long v13 = (w1 & inEveryPlane(1));
    long v14 = v12;
    carry = v13;
    l = v14;
  }

  private void instruction496(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, carry);
    store(at1, v12, -1L);
    long v13 = (w1 & inEveryPlane(1));
    carry = v13;
  }

  private void instruction497(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    a = v13;
    carry = v14;
  }

  private void instruction498(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    b = v13;
    carry = v17;
  }

  private void instruction499(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    c = v13;
    carry = v17;
  }

  private void instruction500(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    d = v13;
    carry = v17;
  }

  private void instruction501(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    e = v13;
    carry = v17;
  }

  private void instruction502(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, 0L);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    long v17 = v12;
    carry = v16;
    h = v17;
  }

  private void instruction503(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, 0L);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    long v17 = v12;
    carry = v16;
    l = v17;
  }

  private void instruction504(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, 0L);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    carry = v16;
  }

  private void instruction505(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    a = v13;
    carry = v17;
  }

  private void instruction506(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    b = v14;
    carry = v15;
  }

  private void instruction507(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    c = v14;
    carry = v15;
  }

  private void instruction508(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    d = v14;
    carry = v15;
  }

  private void instruction509(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    e = v14;
    carry = v15;
  }

  private void instruction510(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = (w1 & inEveryPlane(1));
    long v15 = v13;
    carry = v14;
    h = v15;
  }

  private void instruction511(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = (w1 & inEveryPlane(1));
    long v15 = v13;
    carry = v14;
    l = v15;
  }

  private void instruction512(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = (w1 & inEveryPlane(1));
    carry = v14;
  }

  private void instruction513(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    a = v14;
    carry = v15;
  }

  private void instruction514(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, EVERY_PLANE);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    b = v13;
    carry = v17;
  }

  private void instruction515(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, EVERY_PLANE);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    c = v13;
    carry = v17;
  }

  private void instruction516(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, EVERY_PLANE);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    d = v13;
    carry = v17;
  }

  private void instruction517(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, EVERY_PLANE);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    e = v13;
    carry = v17;
  }

  private void instruction518(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, EVERY_PLANE);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    long v17 = v12;
    carry = v16;
    h = v17;
  }

  private void instruction519(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, EVERY_PLANE);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    long v17 = v12;
    carry = v16;
    l = v17;
  }

  private void instruction520(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, EVERY_PLANE);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    carry = v16;
  }

  private void instruction521(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, EVERY_PLANE);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    a = v13;
    carry = v17;
  }

  private void instruction522(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    b = v13;
    carry = v14;
  }

  private void instruction523(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    c = v13;
    carry = v14;
  }

  private void instruction524(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    d = v13;
    carry = v14;
  }

  private void instruction525(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    e = v13;
    carry = v14;
  }

  private void instruction526(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, 0L);
    store(at1, v12, -1L);
    long v13 = (w1 & inEveryPlane(1));
    long v14 = v12;
    carry = v13;
    h = v14;
  }

  private void instruction527(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, 0L);
    store(at1, v12, -1L);
    long v13 = (w1 & inEveryPlane(1));
    long v14 = v12;
    carry = v13;
    l = v14;
  }

  private void instruction528(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, 0L);
    store(at1, v12, -1L);
    long v13 = (w1 & inEveryPlane(1));
    carry = v13;
  }

  private void instruction529(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    a = v13;
    carry = v14;
  }

  private void instruction530(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFE)), -1L);
    long v12 = (w1 & inEveryPlane(0xFE));
    b = v12;
  }

  private void instruction531(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFE)), -1L);
    long v12 = (w1 & inEveryPlane(0xFE));
    c = v12;
  }

  private void instruction532(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFE)), -1L);
    long v12 = (w1 & inEveryPlane(0xFE));
    d = v12;
  }

  private void instruction533(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFE)), -1L);
    long v12 = (w1 & inEveryPlane(0xFE));
    e = v12;
  }

  private void instruction534(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFE)), -1L);
    long v12 = (w1 & inEveryPlane(0xFE));
    h = v12;
  }

  private void instruction535(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFE)), -1L);
    long v12 = (w1 & inEveryPlane(0xFE));
    l = v12;
  }

  private void instruction536(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFE)), -1L);
  }

  private void instruction537(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFE)), -1L);
    long v12 = (w1 & inEveryPlane(0xFE));
    a = v12;
  }

  private void instruction538(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFD)), -1L);
    long v12 = (w1 & inEveryPlane(0xFD));
    b = v12;
  }

  private void instruction539(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFD)), -1L);
    long v12 = (w1 & inEveryPlane(0xFD));
    c = v12;
  }

  private void instruction540(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFD)), -1L);
    long v12 = (w1 & inEveryPlane(0xFD));
    d = v12;
  }

  private void instruction541(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFD)), -1L);
    long v12 = (w1 & inEveryPlane(0xFD));
    e = v12;
  }

  private void instruction542(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFD)), -1L);
    long v12 = (w1 & inEveryPlane(0xFD));
    h = v12;
  }

  private void instruction543(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFD)), -1L);
    long v12 = (w1 & inEveryPlane(0xFD));
    l = v12;
  }

  private void instruction544(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFD)), -1L);
  }

  private void instruction545(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFD)), -1L);
    long v12 = (w1 & inEveryPlane(0xFD));
    a = v12;
  }

  private void instruction546(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFB)), -1L);
    long v12 = (w1 & inEveryPlane(0xFB));
    b = v12;
  }

  private void instruction547(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFB)), -1L);
    long v12 = (w1 & inEveryPlane(0xFB));
    c = v12;
  }

  private void instruction548(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFB)), -1L);
    long v12 = (w1 & inEveryPlane(0xFB));
    d = v12;
  }

  private void instruction549(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFB)), -1L);
    long v12 = (w1 & inEveryPlane(0xFB));
    e = v12;
  }

  private void instruction550(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFB)), -1L);
    long v12 = (w1 & inEveryPlane(0xFB));
    h = v12;
  }

  private void instruction551(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFB)), -1L);
    long v12 = (w1 & inEveryPlane(0xFB));
    l = v12;
  }

  private void instruction552(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFB)), -1L);
  }

  private void instruction553(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFB)), -1L);
    long v12 = (w1 & inEveryPlane(0xFB));
    a = v12;
  }

  private void instruction554(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xF7)), -1L);
    long v12 = (w1 & inEveryPlane(0xF7));
    b = v12;
  }

  private void instruction555(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xF7)), -1L);
    long v12 = (w1 & inEveryPlane(0xF7));
    c = v12;
  }

  private void instruction556(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xF7)), -1L);
    long v12 = (w1 & inEveryPlane(0xF7));
    d = v12;
  }

  private void instruction557(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xF7)), -1L);
    long v12 = (w1 & inEveryPlane(0xF7));
    e = v12;
  }

  private void instruction558(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xF7)), -1L);
    long v12 = (w1 & inEveryPlane(0xF7));
    h = v12;
  }

  private void instruction559(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xF7)), -1L);
    long v12 = (w1 & inEveryPlane(0xF7));
    l = v12;
  }

  private void instruction560(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xF7)), -1L);
  }

  private void instruction561(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xF7)), -1L);
    long v12 = (w1 & inEveryPlane(0xF7));
    a = v12;
  }

  private void instruction562(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xEF)), -1L);
    long v12 = (w1 & inEveryPlane(0xEF));
    b = v12;
  }

  private void instruction563(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xEF)), -1L);
    long v12 = (w1 & inEveryPlane(0xEF));
    c = v12;
  }

  private void instruction564(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xEF)), -1L);
    long v12 = (w1 & inEveryPlane(0xEF));
    d = v12;
  }

  private void instruction565(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xEF)), -1L);
    long v12 = (w1 & inEveryPlane(0xEF));
    e = v12;
  }

  private void instruction566(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xEF)), -1L);
    long v12 = (w1 & inEveryPlane(0xEF));
    h = v12;
  }

  private void instruction567(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xEF)), -1L);
    long v12 = (w1 & inEveryPlane(0xEF));
    l = v12;
  }

  private void instruction568(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xEF)), -1L);
  }

  private void instruction569(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xEF)), -1L);
    long v12 = (w1 & inEveryPlane(0xEF));
    a = v12;
  }

  private void instruction570(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xDF)), -1L);
    long v12 = (w1 & inEveryPlane(0xDF));
    b = v12;
  }

  private void instruction571(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xDF)), -1L);
    long v12 = (w1 & inEveryPlane(0xDF));
    c = v12;
  }

  private void instruction572(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xDF)), -1L);
    long v12 = (w1 & inEveryPlane(0xDF));
    d = v12;
  }

  private void instruction573(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xDF)), -1L);
    long v12 = (w1 & inEveryPlane(0xDF));
    e = v12;
  }

  private void instruction574(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xDF)), -1L);
    long v12 = (w1 & inEveryPlane(0xDF));
    h = v12;
  }

  private void instruction575(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xDF)), -1L);
    long v12 = (w1 & inEveryPlane(0xDF));
    l = v12;
  }

  private void instruction576(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xDF)), -1L);
  }

  private void instruction577(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xDF)), -1L);
    long v12 = (w1 & inEveryPlane(0xDF));
    a = v12;
  }

  private void instruction578(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xBF)), -1L);
    long v12 = (w1 & inEveryPlane(0xBF));
    b = v12;
  }

  private void instruction579(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xBF)), -1L);
    long v12 = (w1 & inEveryPlane(0xBF));
    c = v12;
  }

  private void instruction580(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xBF)), -1L);
    long v12 = (w1 & inEveryPlane(0xBF));
    d = v12;
  }

  private void instruction581(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xBF)), -1L);
    long v12 = (w1 & inEveryPlane(0xBF));
    e = v12;
  }

  private void instruction582(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xBF)), -1L);
    long v12 = (w1 & inEveryPlane(0xBF));
    h = v12;
  }

  private void instruction583(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xBF)), -1L);
    long v12 = (w1 & inEveryPlane(0xBF));
    l = v12;
  }

  private void instruction584(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xBF)), -1L);
  }

  private void instruction585(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xBF)), -1L);
    long v12 = (w1 & inEveryPlane(0xBF));
    a = v12;
  }

  private void instruction586(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0x7F)), -1L);
    long v12 = (w1 & inEveryPlane(0x7F));
    b = v12;
  }

  private void instruction587(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0x7F)), -1L);
    long v12 = (w1 & inEveryPlane(0x7F));
    c = v12;
  }

  private void instruction588(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0x7F)), -1L);
    long v12 = (w1 & inEveryPlane(0x7F));
    d = v12;
  }

  private void instruction589(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0x7F)), -1L);
    long v12 = (w1 & inEveryPlane(0x7F));
    e = v12;
  }

  private void instruction590(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0x7F)), -1L);
    long v12 = (w1 & inEveryPlane(0x7F));
    h = v12;
  }

  private void instruction591(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0x7F)), -1L);
    long v12 = (w1 & inEveryPlane(0x7F));
    l = v12;
  }

  private void instruction592(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0x7F)), -1L);
  }

  private void instruction593(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0x7F)), -1L);
    long v12 = (w1 & inEveryPlane(0x7F));
    a = v12;
  }

  private void instruction594(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(1)), -1L);
    long v12 = (w1 | inEveryPlane(1));
    b = v12;
  }

  private void instruction595(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(1)), -1L);
    long v12 = (w1 | inEveryPlane(1));
    c = v12;
  }

  private void instruction596(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(1)), -1L);
    long v12 = (w1 | inEveryPlane(1));
    d = v12;
  }

  private void instruction597(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(1)), -1L);
    long v12 = (w1 | inEveryPlane(1));
    e = v12;
  }

  private void instruction598(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(1)), -1L);
    long v12 = (w1 | inEveryPlane(1));
    h = v12;
  }

  private void instruction599(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(1)), -1L);
    long v12 = (w1 | inEveryPlane(1));
    l = v12;
  }

  private void instruction600(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(1)), -1L);
  }

  private void instruction601(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(1)), -1L);
    long v12 = (w1 | inEveryPlane(1));
    a = v12;
  }

  private void instruction602(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(2)), -1L);
    long v12 = (w1 | inEveryPlane(2));
    b = v12;
  }

  private void instruction603(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(2)), -1L);
    long v12 = (w1 | inEveryPlane(2));
    c = v12;
  }

  private void instruction604(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(2)), -1L);
    long v12 = (w1 | inEveryPlane(2));
    d = v12;
  }

  private void instruction605(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(2)), -1L);
    long v12 = (w1 | inEveryPlane(2));
    e = v12;
  }

  private void instruction606(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(2)), -1L);
    long v12 = (w1 | inEveryPlane(2));
    h = v12;
  }

  private void instruction607(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(2)), -1L);
    long v12 = (w1 | inEveryPlane(2));
    l = v12;
  }

  private void instruction608(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(2)), -1L);
  }

  private void instruction609(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(2)), -1L);
    long v12 = (w1 | inEveryPlane(2));
    a = v12;
  }

  private void instruction610(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(4)), -1L);
    long v12 = (w1 | inEveryPlane(4));
    b = v12;
  }

  private void instruction611(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(4)), -1L);
    long v12 = (w1 | inEveryPlane(4));
    c = v12;
  }

  private void instruction612(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(4)), -1L);
    long v12 = (w1 | inEveryPlane(4));
    d = v12;
  }

  private void instruction613(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(4)), -1L);
    long v12 = (w1 | inEveryPlane(4));
    e = v12;
  }

  private void instruction614(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(4)), -1L);
    long v12 = (w1 | inEveryPlane(4));
    h = v12;
  }

  private void instruction615(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(4)), -1L);
    long v12 = (w1 | inEveryPlane(4));
    l = v12;
  }

  private void instruction616(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(4)), -1L);
  }

  private void instruction617(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(4)), -1L);
    long v12 = (w1 | inEveryPlane(4));
    a = v12;
  }

  private void instruction618(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(8)), -1L);
    long v12 = (w1 | inEveryPlane(8));
    b = v12;
  }

  private void instruction619(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(8)), -1L);
    long v12 = (w1 | inEveryPlane(8));
    c = v12;
  }

  private void instruction620(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(8)), -1L);
    long v12 = (w1 | inEveryPlane(8));
    d = v12;
  }

  private void instruction621(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(8)), -1L);
    long v12 = (w1 | inEveryPlane(8));
    e = v12;
  }

  private void instruction622(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(8)), -1L);
    long v12 = (w1 | inEveryPlane(8));
    h = v12;
  }

  private void instruction623(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(8)), -1L);
    long v12 = (w1 | inEveryPlane(8));
    l = v12;
  }

  private void instruction624(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(8)), -1L);
  }

  private void instruction625(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(8)), -1L);
    long v12 = (w1 | inEveryPlane(8));
    a = v12;
  }

  private void instruction626(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x10)), -1L);
    long v12 = (w1 | inEveryPlane(0x10));
    b = v12;
  }

  private void instruction627(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x10)), -1L);
    long v12 = (w1 | inEveryPlane(0x10));
    c = v12;
  }

  private void instruction628(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x10)), -1L);
    long v12 = (w1 | inEveryPlane(0x10));
    d = v12;
  }

  private void instruction629(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x10)), -1L);
    long v12 = (w1 | inEveryPlane(0x10));
    e = v12;
  }

  private void instruction630(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x10)), -1L);
    long v12 = (w1 | inEveryPlane(0x10));
    h = v12;
  }

  private void instruction631(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x10)), -1L);
    long v12 = (w1 | inEveryPlane(0x10));
    l = v12;
  }

  private void instruction632(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x10)), -1L);
  }

  private void instruction633(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x10)), -1L);
    long v12 = (w1 | inEveryPlane(0x10));
    a = v12;
  }

  private void instruction634(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x20)), -1L);
    long v12 = (w1 | inEveryPlane(0x20));
    b = v12;
  }

  private void instruction635(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x20)), -1L);
    long v12 = (w1 | inEveryPlane(0x20));
    c = v12;
  }

  private void instruction636(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x20)), -1L);
    long v12 = (w1 | inEveryPlane(0x20));
    d = v12;
  }

  private void instruction637(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x20)), -1L);
    long v12 = (w1 | inEveryPlane(0x20));
    e = v12;
  }

  private void instruction638(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x20)), -1L);
    long v12 = (w1 | inEveryPlane(0x20));
    h = v12;
  }

  private void instruction639(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x20)), -1L);
    long v12 = (w1 | inEveryPlane(0x20));
    l = v12;
  }

  private void instruction640(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x20)), -1L);
  }

  private void instruction641(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x20)), -1L);
    long v12 = (w1 | inEveryPlane(0x20));
    a = v12;
  }

  private void instruction642(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x40)), -1L);
    long v12 = (w1 | inEveryPlane(0x40));
    b = v12;
  }

  private void instruction643(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x40)), -1L);
    long v12 = (w1 | inEveryPlane(0x40));
    c = v12;
  }

  private void instruction644(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x40)), -1L);
    long v12 = (w1 | inEveryPlane(0x40));
    d = v12;
  }

  private void instruction645(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x40)), -1L);
    long v12 = (w1 | inEveryPlane(0x40));
    e = v12;
  }

  private void instruction646(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x40)), -1L);
    long v12 = (w1 | inEveryPlane(0x40));
    h = v12;
  }

  private void instruction647(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x40)), -1L);
    long v12 = (w1 | inEveryPlane(0x40));
    l = v12;
  }

  private void instruction648(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x40)), -1L);
  }

  private void instruction649(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x40)), -1L);
    long v12 = (w1 | inEveryPlane(0x40));
    a = v12;
  }

  private void instruction650(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x80)), -1L);
    long v12 = (w1 | inEveryPlane(0x80));
    b = v12;
  }

  private void instruction651(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x80)), -1L);
    long v12 = (w1 | inEveryPlane(0x80));
    c = v12;
  }

  private void instruction652(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x80)), -1L);
    long v12 = (w1 | inEveryPlane(0x80));
    d = v12;
  }

  private void instruction653(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x80)), -1L);
    long v12 = (w1 | inEveryPlane(0x80));
    e = v12;
  }

  private void instruction654(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x80)), -1L);
    long v12 = (w1 | inEveryPlane(0x80));
    h = v12;
  }

  private void instruction655(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x80)), -1L);
    long v12 = (w1 | inEveryPlane(0x80));
    l = v12;
  }

  private void instruction656(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x80)), -1L);
  }

  private void instruction657(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (ixh == inEveryPlane((int) ixh) && ixl == inEveryPlane((int) ixl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) ixh & 0xFF) << 8) | ((int) ixl & 0xFF));
      int v3 = (((((v2 == ix()) || alignment.takesTheMachines(ix())) ? ix() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = ix();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (ixh >>> k) & 0xFF) << 8) | ((int) (ixl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x80)), -1L);
    long v12 = (w1 | inEveryPlane(0x80));
    a = v12;
  }

  private void instruction658(int pc) {
    int v0 = (pc + 4);
    int v1 = ((sp() - 2) & 0xFFFF);
    int v2 = ((v1 + 1) & 0xFFFF);
    if (((machineF() & 0x40) == 0x40)) store(v2, inEveryPlane(((v0 >> 8) & 0xFF)), -1L);
    int v3 = v1;
    if (((machineF() & 0x40) == 0x40)) store(v3, inEveryPlane((v0 & 0xFF)), -1L);
  }

  private void instruction659(int pc) {
    int v0 = (pc + 4);
    int v1 = ((sp() - 2) & 0xFFFF);
    int v2 = ((v1 + 1) & 0xFFFF);
    store(v2, inEveryPlane(((v0 >> 8) & 0xFF)), -1L);
    int v3 = v1;
    store(v3, inEveryPlane((v0 & 0xFF)), -1L);
  }

  private void instruction660(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = add(w0, a, carry);
    long v2 = v1;
    long v3 = borrows(v1, w0, a);
    long v4 = v3;
    a = v2;
    carry = v4;
  }

  private void instruction661(int pc) {
    long v0 = sub(carry, EVERY_PLANE, 0L);
    int v1 = (pc + 4);
    int v2 = ((sp() - 2) & 0xFFFF);
    int v3 = ((v2 + 1) & 0xFFFF);
    store(v3, inEveryPlane(((v1 >> 8) & 0xFF)), v0);
    int v4 = v2;
    store(v4, inEveryPlane((v1 & 0xFF)), v0);
  }

  private void instruction662(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = sub(a, w0, 0L);
    long v2 = v1;
    long v3 = borrows(a, w0, v1);
    long v4 = v3;
    a = v2;
    carry = v4;
  }

  private void instruction663(int pc) {
    long v0 = sub(carry, carry, carry);
    int v1 = (pc + 4);
    int v2 = ((sp() - 2) & 0xFFFF);
    int v3 = ((v2 + 1) & 0xFFFF);
    store(v3, inEveryPlane(((v1 >> 8) & 0xFF)), v0);
    int v4 = v2;
    store(v4, inEveryPlane((v1 & 0xFF)), v0);
  }

  private void instruction664(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = sub(a, w0, carry);
    long v2 = v1;
    long v3 = borrows(a, w0, v1);
    long v4 = v3;
    a = v2;
    carry = v4;
  }

  private void instruction665(int pc) {
    int v0 = sp();
    long w0 = load(v0);
    int v1 = ((sp() + 1) & 0xFFFF);
    long w1 = load(v1);
    long v2 = w1;
    long v3 = w0;
    ixh = v2;
    ixl = v3;
  }

  private void instruction666(int pc) {
    int v0 = sp();
    long w0 = load(v0);
    int v1 = ((sp() + 1) & 0xFFFF);
    int v2 = v1;
    long w1 = load(v2);
    int v3 = v1;
    store(v3, ixh, -1L);
    int v4 = sp();
    store(v4, ixl, -1L);
    long v5 = w1;
    long v6 = w0;
    ixh = v5;
    ixl = v6;
  }

  private void instruction667(int pc) {
    int v0 = (pc + 4);
    int v1 = ((sp() - 2) & 0xFFFF);
    int v2 = ((v1 + 1) & 0xFFFF);
    if (!(((machineF() & 4) == 4))) store(v2, inEveryPlane(((v0 >> 8) & 0xFF)), -1L);
    int v3 = v1;
    if (!(((machineF() & 4) == 4))) store(v3, inEveryPlane((v0 & 0xFF)), -1L);
  }

  private void instruction668(int pc) {
    int v0 = ((sp() - 2) & 0xFFFF);
    int v1 = ((v0 + 1) & 0xFFFF);
    store(v1, ixh, -1L);
    int v2 = v0;
    store(v2, ixl, -1L);
  }

  private void instruction669(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = (w0 & a);
    long v2 = inEveryPlane(0);
    a = v1;
    carry = v2;
  }

  private void instruction670(int pc) {
    long v0 = h;
    long v1 = l;
    long v2 = d;
    long v3 = e;
    d = v0;
    e = v1;
    h = v2;
    l = v3;
  }

  private void instruction671(int pc) {
    int v0 = (pc + 4);
    int v1 = ((sp() - 2) & 0xFFFF);
    int v2 = ((v1 + 1) & 0xFFFF);
    if (((machineF() & 4) == 4)) store(v2, inEveryPlane(((v0 >> 8) & 0xFF)), -1L);
    int v3 = v1;
    if (((machineF() & 4) == 4)) store(v3, inEveryPlane((v0 & 0xFF)), -1L);
  }

  private void instruction672(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = (w0 ^ a);
    long v2 = inEveryPlane(0);
    a = v1;
    carry = v2;
  }

  private void instruction673(int pc) {
    int v0 = sp();
    long w0 = load(v0);
    int v1 = ((sp() + 1) & 0xFFFF);
    long w1 = load(v1);
    long v2 = w1;
    long v3 = (w0 & inEveryPlane(1));
    a = v2;
    carry = v3;
  }

  private void instruction674(int pc) {
    int v0 = (pc + 4);
    int v1 = ((sp() - 2) & 0xFFFF);
    int v2 = ((v1 + 1) & 0xFFFF);
    if (!(((machineF() & 0x80) == 0x80))) store(v2, inEveryPlane(((v0 >> 8) & 0xFF)), -1L);
    int v3 = v1;
    if (!(((machineF() & 0x80) == 0x80))) store(v3, inEveryPlane((v0 & 0xFF)), -1L);
  }

  private void instruction675(int pc) {
    long v0 = (long) ((((((int) a & 0xFF) << 8) | machineF()) >> 8))
        | (long) ((((((int) (a >>> 8) & 0xFF) << 8) | machineF()) >> 8)) << 8
        | (long) ((((((int) (a >>> 16) & 0xFF) << 8) | machineF()) >> 8)) << 16
        | (long) ((((((int) (a >>> 24) & 0xFF) << 8) | machineF()) >> 8)) << 24
        | (long) ((((((int) (a >>> 32) & 0xFF) << 8) | machineF()) >> 8)) << 32
        | (long) ((((((int) (a >>> 40) & 0xFF) << 8) | machineF()) >> 8)) << 40
        | (long) ((((((int) (a >>> 48) & 0xFF) << 8) | machineF()) >> 8)) << 48
        | (long) ((((((int) (a >>> 56) & 0xFF) << 8) | machineF()) >> 8)) << 56;
    int v1 = ((sp() - 2) & 0xFFFF);
    int v2 = ((v1 + 1) & 0xFFFF);
    store(v2, v0, -1L);
    int v3 = v1;
    store(v3, (inEveryPlane((machineF() & 0xFE)) | carry), -1L);
  }

  private void instruction676(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = (w0 | a);
    long v2 = inEveryPlane(0);
    a = v1;
    carry = v2;
  }

  private void instruction677(int pc) {
    int v0 = (pc + 4);
    int v1 = ((sp() - 2) & 0xFFFF);
    int v2 = ((v1 + 1) & 0xFFFF);
    if (((machineF() & 0x80) == 0x80)) store(v2, inEveryPlane(((v0 >> 8) & 0xFF)), -1L);
    int v3 = v1;
    if (((machineF() & 0x80) == 0x80)) store(v3, inEveryPlane((v0 & 0xFF)), -1L);
  }

  private void instruction678(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = sub(a, w0, 0L);
    long v2 = borrows(a, w0, v1);
    long v3 = v2;
    carry = v3;
  }

  private void instruction679(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    long w0 = load(v0);
    long v1 = sub(a, w0, carry);
    long v2 = v1;
    long v3 = borrows(a, w0, v1);
    long v4 = v3;
    a = v2;
    carry = v4;
  }

  private void instruction680(int pc) {
    int v0 = sp();
    long w0 = load(v0);
    int v1 = ((sp() + 1) & 0xFFFF);
    long w1 = load(v1);
    long v2 = w1;
    long v3 = w0;
    h = v2;
    l = v3;
  }

  private void instruction681(int pc) {
    int v0 = sp();
    long w0 = load(v0);
    int v1 = ((sp() + 1) & 0xFFFF);
    int v2 = v1;
    long w1 = load(v2);
    int v3 = v1;
    store(v3, h, -1L);
    int v4 = sp();
    store(v4, l, -1L);
    long v5 = w1;
    long v6 = w0;
    h = v5;
    l = v6;
  }

  private void instruction682(int pc) {
    int v0 = (pc + 3);
    int v1 = ((sp() - 2) & 0xFFFF);
    int v2 = ((v1 + 1) & 0xFFFF);
    if (!(((machineF() & 4) == 4))) store(v2, inEveryPlane(((v0 >> 8) & 0xFF)), -1L);
    int v3 = v1;
    if (!(((machineF() & 4) == 4))) store(v3, inEveryPlane((v0 & 0xFF)), -1L);
  }

  private void instruction683(int pc) {
    int v0 = ((sp() - 2) & 0xFFFF);
    int v1 = ((v0 + 1) & 0xFFFF);
    store(v1, h, -1L);
    int v2 = v0;
    store(v2, l, -1L);
  }

  private void instruction684(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    long w0 = load(v0);
    long v1 = (w0 & a);
    long v2 = inEveryPlane(0);
    a = v1;
    carry = v2;
  }

  private void instruction685(int pc) {
    int v0 = (pc + 3);
    int v1 = ((sp() - 2) & 0xFFFF);
    int v2 = ((v1 + 1) & 0xFFFF);
    if (((machineF() & 4) == 4)) store(v2, inEveryPlane(((v0 >> 8) & 0xFF)), -1L);
    int v3 = v1;
    if (((machineF() & 4) == 4)) store(v3, inEveryPlane((v0 & 0xFF)), -1L);
  }

  private void instruction686(int pc) {
    portRead = true;
    long v0 = inEveryPlane(0xFF);
    b = v0;
  }

  private void instruction687(int pc) {
    int v0 = ((((((int) h & 0xFF) << 8) | ((int) l & 0xFF)) - ((((int) b & 0xFF) << 8) | ((int) c & 0xFF))) - ((int) carry & 0xFF));
    int v1 = ((((((int) (h >>> 8) & 0xFF) << 8) | ((int) (l >>> 8) & 0xFF)) - ((((int) (b >>> 8) & 0xFF) << 8) | ((int) (c >>> 8) & 0xFF))) - ((int) (carry >>> 8) & 0xFF));
    int v2 = ((((((int) (h >>> 16) & 0xFF) << 8) | ((int) (l >>> 16) & 0xFF)) - ((((int) (b >>> 16) & 0xFF) << 8) | ((int) (c >>> 16) & 0xFF))) - ((int) (carry >>> 16) & 0xFF));
    int v3 = ((((((int) (h >>> 24) & 0xFF) << 8) | ((int) (l >>> 24) & 0xFF)) - ((((int) (b >>> 24) & 0xFF) << 8) | ((int) (c >>> 24) & 0xFF))) - ((int) (carry >>> 24) & 0xFF));
    int v4 = ((((((int) (h >>> 32) & 0xFF) << 8) | ((int) (l >>> 32) & 0xFF)) - ((((int) (b >>> 32) & 0xFF) << 8) | ((int) (c >>> 32) & 0xFF))) - ((int) (carry >>> 32) & 0xFF));
    int v5 = ((((((int) (h >>> 40) & 0xFF) << 8) | ((int) (l >>> 40) & 0xFF)) - ((((int) (b >>> 40) & 0xFF) << 8) | ((int) (c >>> 40) & 0xFF))) - ((int) (carry >>> 40) & 0xFF));
    int v6 = ((((((int) (h >>> 48) & 0xFF) << 8) | ((int) (l >>> 48) & 0xFF)) - ((((int) (b >>> 48) & 0xFF) << 8) | ((int) (c >>> 48) & 0xFF))) - ((int) (carry >>> 48) & 0xFF));
    int v7 = ((((((int) (h >>> 56) & 0xFF) << 8) | ((int) (l >>> 56) & 0xFF)) - ((((int) (b >>> 56) & 0xFF) << 8) | ((int) (c >>> 56) & 0xFF))) - ((int) (carry >>> 56) & 0xFF));
    long v8 = (long) (((((((v0 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0))
        | (long) (((((((v1 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 8
        | (long) (((((((v2 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 16
        | (long) (((((((v3 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 24
        | (long) (((((((v4 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 32
        | (long) (((((((v5 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 40
        | (long) (((((((v6 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 48
        | (long) (((((((v7 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 56;
    long v9 = v8;
    long v10 = (long) (((v0 >> 8) & 0xFF))
        | (long) (((v1 >> 8) & 0xFF)) << 8
        | (long) (((v2 >> 8) & 0xFF)) << 16
        | (long) (((v3 >> 8) & 0xFF)) << 24
        | (long) (((v4 >> 8) & 0xFF)) << 32
        | (long) (((v5 >> 8) & 0xFF)) << 40
        | (long) (((v6 >> 8) & 0xFF)) << 48
        | (long) (((v7 >> 8) & 0xFF)) << 56;
    long v11 = v10;
    long v12 = (long) ((v0 & 0xFF))
        | (long) ((v1 & 0xFF)) << 8
        | (long) ((v2 & 0xFF)) << 16
        | (long) ((v3 & 0xFF)) << 24
        | (long) ((v4 & 0xFF)) << 32
        | (long) ((v5 & 0xFF)) << 40
        | (long) ((v6 & 0xFF)) << 48
        | (long) ((v7 & 0xFF)) << 56;
    long v13 = v12;
    carry = v9;
    h = v11;
    l = v13;
  }

  private void instruction688(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v4 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
      at3 = v4;
    } else {
      at3 = at(w1, w0);
    }
    store(at3, c, -1L);
    int at5;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v6 = ((int) w1 & 0xFF);
      int v7 = ((int) w0 & 0xFF);
      int v8 = ((v6 << 8) | v7);
      at5 = ((v8 + 1) & 0xFFFF);
    } else {
      int v9 = pc;
      int v10 = v9;
      long high11 = 0, low11 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v12 = ((int) (w1 >>> k) & 0xFF);
        int v13 = ((int) (w0 >>> k) & 0xFF);
        int v14 = ((v12 << 8) | v13);
        int v15 = ((v14 + 1) & 0xFFFF);
        high11 |= (long) (v15 >> 8 & 0xFF) << k;
        low11 |= (long) (v15 & 0xFF) << k;
      }
      at5 = at(high11, low11);
    }
    store(at5, b, -1L);
  }

  private void instruction689(int pc) {
    long v0 = sub(0L, a, 0L);
    long v1 = v0;
    long v2 = borrows(0L, a, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction690(int pc) {
    portRead = true;
    long v0 = inEveryPlane(0xFF);
    c = v0;
  }

  private void instruction691(int pc) {
    int v0 = ((((((int) b & 0xFF) << 8) | ((int) c & 0xFF)) + ((((int) h & 0xFF) << 8) | ((int) l & 0xFF))) + ((int) carry & 0xFF));
    int v1 = ((((((int) (b >>> 8) & 0xFF) << 8) | ((int) (c >>> 8) & 0xFF)) + ((((int) (h >>> 8) & 0xFF) << 8) | ((int) (l >>> 8) & 0xFF))) + ((int) (carry >>> 8) & 0xFF));
    int v2 = ((((((int) (b >>> 16) & 0xFF) << 8) | ((int) (c >>> 16) & 0xFF)) + ((((int) (h >>> 16) & 0xFF) << 8) | ((int) (l >>> 16) & 0xFF))) + ((int) (carry >>> 16) & 0xFF));
    int v3 = ((((((int) (b >>> 24) & 0xFF) << 8) | ((int) (c >>> 24) & 0xFF)) + ((((int) (h >>> 24) & 0xFF) << 8) | ((int) (l >>> 24) & 0xFF))) + ((int) (carry >>> 24) & 0xFF));
    int v4 = ((((((int) (b >>> 32) & 0xFF) << 8) | ((int) (c >>> 32) & 0xFF)) + ((((int) (h >>> 32) & 0xFF) << 8) | ((int) (l >>> 32) & 0xFF))) + ((int) (carry >>> 32) & 0xFF));
    int v5 = ((((((int) (b >>> 40) & 0xFF) << 8) | ((int) (c >>> 40) & 0xFF)) + ((((int) (h >>> 40) & 0xFF) << 8) | ((int) (l >>> 40) & 0xFF))) + ((int) (carry >>> 40) & 0xFF));
    int v6 = ((((((int) (b >>> 48) & 0xFF) << 8) | ((int) (c >>> 48) & 0xFF)) + ((((int) (h >>> 48) & 0xFF) << 8) | ((int) (l >>> 48) & 0xFF))) + ((int) (carry >>> 48) & 0xFF));
    int v7 = ((((((int) (b >>> 56) & 0xFF) << 8) | ((int) (c >>> 56) & 0xFF)) + ((((int) (h >>> 56) & 0xFF) << 8) | ((int) (l >>> 56) & 0xFF))) + ((int) (carry >>> 56) & 0xFF));
    long v8 = (long) (((((((v0 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0))
        | (long) (((((((v1 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 8
        | (long) (((((((v2 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 16
        | (long) (((((((v3 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 24
        | (long) (((((((v4 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 32
        | (long) (((((((v5 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 40
        | (long) (((((((v6 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 48
        | (long) (((((((v7 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 56;
    long v9 = v8;
    long v10 = (long) (((v0 >> 8) & 0xFF))
        | (long) (((v1 >> 8) & 0xFF)) << 8
        | (long) (((v2 >> 8) & 0xFF)) << 16
        | (long) (((v3 >> 8) & 0xFF)) << 24
        | (long) (((v4 >> 8) & 0xFF)) << 32
        | (long) (((v5 >> 8) & 0xFF)) << 40
        | (long) (((v6 >> 8) & 0xFF)) << 48
        | (long) (((v7 >> 8) & 0xFF)) << 56;
    long v11 = v10;
    long v12 = (long) ((v0 & 0xFF))
        | (long) ((v1 & 0xFF)) << 8
        | (long) ((v2 & 0xFF)) << 16
        | (long) ((v3 & 0xFF)) << 24
        | (long) ((v4 & 0xFF)) << 32
        | (long) ((v5 & 0xFF)) << 40
        | (long) ((v6 & 0xFF)) << 48
        | (long) ((v7 & 0xFF)) << 56;
    long v13 = v12;
    carry = v9;
    h = v11;
    l = v13;
  }

  private void instruction692(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v4 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
      at3 = v4;
    } else {
      at3 = at(w1, w0);
    }
    long w2 = load(at3);
    int at5;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v6 = ((int) w1 & 0xFF);
      int v7 = ((int) w0 & 0xFF);
      int v8 = ((v6 << 8) | v7);
      at5 = ((v8 + 1) & 0xFFFF);
    } else {
      int v9 = pc;
      int v10 = v9;
      long high11 = 0, low11 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v12 = ((int) (w1 >>> k) & 0xFF);
        int v13 = ((int) (w0 >>> k) & 0xFF);
        int v14 = ((v12 << 8) | v13);
        int v15 = ((v14 + 1) & 0xFFFF);
        high11 |= (long) (v15 >> 8 & 0xFF) << k;
        low11 |= (long) (v15 & 0xFF) << k;
      }
      at5 = at(high11, low11);
    }
    long w3 = load(at5);
    long v16 = w3;
    long v17 = w2;
    b = v16;
    c = v17;
  }

  private void instruction693(int pc) {
    portRead = true;
    long v0 = inEveryPlane(0xFF);
    d = v0;
  }

  private void instruction694(int pc) {
    int v0 = ((((((int) h & 0xFF) << 8) | ((int) l & 0xFF)) - ((((int) d & 0xFF) << 8) | ((int) e & 0xFF))) - ((int) carry & 0xFF));
    int v1 = ((((((int) (h >>> 8) & 0xFF) << 8) | ((int) (l >>> 8) & 0xFF)) - ((((int) (d >>> 8) & 0xFF) << 8) | ((int) (e >>> 8) & 0xFF))) - ((int) (carry >>> 8) & 0xFF));
    int v2 = ((((((int) (h >>> 16) & 0xFF) << 8) | ((int) (l >>> 16) & 0xFF)) - ((((int) (d >>> 16) & 0xFF) << 8) | ((int) (e >>> 16) & 0xFF))) - ((int) (carry >>> 16) & 0xFF));
    int v3 = ((((((int) (h >>> 24) & 0xFF) << 8) | ((int) (l >>> 24) & 0xFF)) - ((((int) (d >>> 24) & 0xFF) << 8) | ((int) (e >>> 24) & 0xFF))) - ((int) (carry >>> 24) & 0xFF));
    int v4 = ((((((int) (h >>> 32) & 0xFF) << 8) | ((int) (l >>> 32) & 0xFF)) - ((((int) (d >>> 32) & 0xFF) << 8) | ((int) (e >>> 32) & 0xFF))) - ((int) (carry >>> 32) & 0xFF));
    int v5 = ((((((int) (h >>> 40) & 0xFF) << 8) | ((int) (l >>> 40) & 0xFF)) - ((((int) (d >>> 40) & 0xFF) << 8) | ((int) (e >>> 40) & 0xFF))) - ((int) (carry >>> 40) & 0xFF));
    int v6 = ((((((int) (h >>> 48) & 0xFF) << 8) | ((int) (l >>> 48) & 0xFF)) - ((((int) (d >>> 48) & 0xFF) << 8) | ((int) (e >>> 48) & 0xFF))) - ((int) (carry >>> 48) & 0xFF));
    int v7 = ((((((int) (h >>> 56) & 0xFF) << 8) | ((int) (l >>> 56) & 0xFF)) - ((((int) (d >>> 56) & 0xFF) << 8) | ((int) (e >>> 56) & 0xFF))) - ((int) (carry >>> 56) & 0xFF));
    long v8 = (long) (((((((v0 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0))
        | (long) (((((((v1 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 8
        | (long) (((((((v2 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 16
        | (long) (((((((v3 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 24
        | (long) (((((((v4 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 32
        | (long) (((((((v5 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 40
        | (long) (((((((v6 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 48
        | (long) (((((((v7 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 56;
    long v9 = v8;
    long v10 = (long) (((v0 >> 8) & 0xFF))
        | (long) (((v1 >> 8) & 0xFF)) << 8
        | (long) (((v2 >> 8) & 0xFF)) << 16
        | (long) (((v3 >> 8) & 0xFF)) << 24
        | (long) (((v4 >> 8) & 0xFF)) << 32
        | (long) (((v5 >> 8) & 0xFF)) << 40
        | (long) (((v6 >> 8) & 0xFF)) << 48
        | (long) (((v7 >> 8) & 0xFF)) << 56;
    long v11 = v10;
    long v12 = (long) ((v0 & 0xFF))
        | (long) ((v1 & 0xFF)) << 8
        | (long) ((v2 & 0xFF)) << 16
        | (long) ((v3 & 0xFF)) << 24
        | (long) ((v4 & 0xFF)) << 32
        | (long) ((v5 & 0xFF)) << 40
        | (long) ((v6 & 0xFF)) << 48
        | (long) ((v7 & 0xFF)) << 56;
    long v13 = v12;
    carry = v9;
    h = v11;
    l = v13;
  }

  private void instruction695(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v4 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
      at3 = v4;
    } else {
      at3 = at(w1, w0);
    }
    store(at3, e, -1L);
    int at5;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v6 = ((int) w1 & 0xFF);
      int v7 = ((int) w0 & 0xFF);
      int v8 = ((v6 << 8) | v7);
      at5 = ((v8 + 1) & 0xFFFF);
    } else {
      int v9 = pc;
      int v10 = v9;
      long high11 = 0, low11 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v12 = ((int) (w1 >>> k) & 0xFF);
        int v13 = ((int) (w0 >>> k) & 0xFF);
        int v14 = ((v12 << 8) | v13);
        int v15 = ((v14 + 1) & 0xFFFF);
        high11 |= (long) (v15 >> 8 & 0xFF) << k;
        low11 |= (long) (v15 & 0xFF) << k;
      }
      at5 = at(high11, low11);
    }
    store(at5, d, -1L);
  }

  private void instruction696(int pc) {
    long v0 = inEveryPlane((i() & 0xFF));
    a = v0;
  }

  private void instruction697(int pc) {
    portRead = true;
    long v0 = inEveryPlane(0xFF);
    e = v0;
  }

  private void instruction698(int pc) {
    int v0 = ((((((int) d & 0xFF) << 8) | ((int) e & 0xFF)) + ((((int) h & 0xFF) << 8) | ((int) l & 0xFF))) + ((int) carry & 0xFF));
    int v1 = ((((((int) (d >>> 8) & 0xFF) << 8) | ((int) (e >>> 8) & 0xFF)) + ((((int) (h >>> 8) & 0xFF) << 8) | ((int) (l >>> 8) & 0xFF))) + ((int) (carry >>> 8) & 0xFF));
    int v2 = ((((((int) (d >>> 16) & 0xFF) << 8) | ((int) (e >>> 16) & 0xFF)) + ((((int) (h >>> 16) & 0xFF) << 8) | ((int) (l >>> 16) & 0xFF))) + ((int) (carry >>> 16) & 0xFF));
    int v3 = ((((((int) (d >>> 24) & 0xFF) << 8) | ((int) (e >>> 24) & 0xFF)) + ((((int) (h >>> 24) & 0xFF) << 8) | ((int) (l >>> 24) & 0xFF))) + ((int) (carry >>> 24) & 0xFF));
    int v4 = ((((((int) (d >>> 32) & 0xFF) << 8) | ((int) (e >>> 32) & 0xFF)) + ((((int) (h >>> 32) & 0xFF) << 8) | ((int) (l >>> 32) & 0xFF))) + ((int) (carry >>> 32) & 0xFF));
    int v5 = ((((((int) (d >>> 40) & 0xFF) << 8) | ((int) (e >>> 40) & 0xFF)) + ((((int) (h >>> 40) & 0xFF) << 8) | ((int) (l >>> 40) & 0xFF))) + ((int) (carry >>> 40) & 0xFF));
    int v6 = ((((((int) (d >>> 48) & 0xFF) << 8) | ((int) (e >>> 48) & 0xFF)) + ((((int) (h >>> 48) & 0xFF) << 8) | ((int) (l >>> 48) & 0xFF))) + ((int) (carry >>> 48) & 0xFF));
    int v7 = ((((((int) (d >>> 56) & 0xFF) << 8) | ((int) (e >>> 56) & 0xFF)) + ((((int) (h >>> 56) & 0xFF) << 8) | ((int) (l >>> 56) & 0xFF))) + ((int) (carry >>> 56) & 0xFF));
    long v8 = (long) (((((((v0 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0))
        | (long) (((((((v1 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 8
        | (long) (((((((v2 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 16
        | (long) (((((((v3 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 24
        | (long) (((((((v4 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 32
        | (long) (((((((v5 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 40
        | (long) (((((((v6 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 48
        | (long) (((((((v7 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 56;
    long v9 = v8;
    long v10 = (long) (((v0 >> 8) & 0xFF))
        | (long) (((v1 >> 8) & 0xFF)) << 8
        | (long) (((v2 >> 8) & 0xFF)) << 16
        | (long) (((v3 >> 8) & 0xFF)) << 24
        | (long) (((v4 >> 8) & 0xFF)) << 32
        | (long) (((v5 >> 8) & 0xFF)) << 40
        | (long) (((v6 >> 8) & 0xFF)) << 48
        | (long) (((v7 >> 8) & 0xFF)) << 56;
    long v11 = v10;
    long v12 = (long) ((v0 & 0xFF))
        | (long) ((v1 & 0xFF)) << 8
        | (long) ((v2 & 0xFF)) << 16
        | (long) ((v3 & 0xFF)) << 24
        | (long) ((v4 & 0xFF)) << 32
        | (long) ((v5 & 0xFF)) << 40
        | (long) ((v6 & 0xFF)) << 48
        | (long) ((v7 & 0xFF)) << 56;
    long v13 = v12;
    carry = v9;
    h = v11;
    l = v13;
  }

  private void instruction699(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v4 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
      at3 = v4;
    } else {
      at3 = at(w1, w0);
    }
    long w2 = load(at3);
    int at5;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v6 = ((int) w1 & 0xFF);
      int v7 = ((int) w0 & 0xFF);
      int v8 = ((v6 << 8) | v7);
      at5 = ((v8 + 1) & 0xFFFF);
    } else {
      int v9 = pc;
      int v10 = v9;
      long high11 = 0, low11 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v12 = ((int) (w1 >>> k) & 0xFF);
        int v13 = ((int) (w0 >>> k) & 0xFF);
        int v14 = ((v12 << 8) | v13);
        int v15 = ((v14 + 1) & 0xFFFF);
        high11 |= (long) (v15 >> 8 & 0xFF) << k;
        low11 |= (long) (v15 & 0xFF) << k;
      }
      at5 = at(high11, low11);
    }
    long w3 = load(at5);
    long v16 = w3;
    long v17 = w2;
    d = v16;
    e = v17;
  }

  private void instruction700(int pc) {
    long v0 = inEveryPlane(((r() & 0x80 | r() + 2 & 0x7F) & 0xFF));
    a = v0;
  }

  private void instruction701(int pc) {
    portRead = true;
    long v0 = inEveryPlane(0xFF);
    h = v0;
  }

  private void instruction702(int pc) {
    long v0 = add(0L, 0L, carry);
    long v1 = v0;
    long v2 = sub(v0, v0, v0);
    long v3 = v2;
    long v4 = add(v2, v2, v0);
    long v5 = v4;
    carry = v1;
    h = v3;
    l = v5;
  }

  private void instruction703(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v4 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
      at3 = v4;
    } else {
      at3 = at(w1, w0);
    }
    store(at3, l, -1L);
    int at5;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v6 = ((int) w1 & 0xFF);
      int v7 = ((int) w0 & 0xFF);
      int v8 = ((v6 << 8) | v7);
      at5 = ((v8 + 1) & 0xFFFF);
    } else {
      int v9 = pc;
      int v10 = v9;
      long high11 = 0, low11 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v12 = ((int) (w1 >>> k) & 0xFF);
        int v13 = ((int) (w0 >>> k) & 0xFF);
        int v14 = ((v12 << 8) | v13);
        int v15 = ((v14 + 1) & 0xFFFF);
        high11 |= (long) (v15 >> 8 & 0xFF) << k;
        low11 |= (long) (v15 & 0xFF) << k;
      }
      at5 = at(high11, low11);
    }
    store(at5, h, -1L);
  }

  private void instruction704(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = v1;
    } else {
      at0 = at(h, l);
    }
    long w0 = load(at0);
    long v2 = rrdByte(a, w0);
    store(at0, v2, -1L);
    long v3 = rrdA(a, w0);
    long v4 = v3;
    a = v4;
  }

  private void instruction705(int pc) {
    portRead = true;
    long v0 = inEveryPlane(0xFF);
    l = v0;
  }

  private void instruction706(int pc) {
    long v0 = borrows(h, h, h);
    long v1 = v0;
    long v2 = borrows(v0, l, v0);
    long v3 = add(h, h, v2);
    long v4 = v3;
    long v5 = add(l, l, carry);
    long v6 = v5;
    carry = v1;
    h = v4;
    l = v6;
  }

  private void instruction707(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v4 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
      at3 = v4;
    } else {
      at3 = at(w1, w0);
    }
    long w2 = load(at3);
    int at5;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v6 = ((int) w1 & 0xFF);
      int v7 = ((int) w0 & 0xFF);
      int v8 = ((v6 << 8) | v7);
      at5 = ((v8 + 1) & 0xFFFF);
    } else {
      int v9 = pc;
      int v10 = v9;
      long high11 = 0, low11 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v12 = ((int) (w1 >>> k) & 0xFF);
        int v13 = ((int) (w0 >>> k) & 0xFF);
        int v14 = ((v12 << 8) | v13);
        int v15 = ((v14 + 1) & 0xFFFF);
        high11 |= (long) (v15 >> 8 & 0xFF) << k;
        low11 |= (long) (v15 & 0xFF) << k;
      }
      at5 = at(high11, low11);
    }
    long w3 = load(at5);
    long v16 = w3;
    long v17 = w2;
    h = v16;
    l = v17;
  }

  private void instruction708(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = v1;
    } else {
      at0 = at(h, l);
    }
    long w0 = load(at0);
    long v2 = rldByte(a, w0);
    store(at0, v2, -1L);
    long v3 = rldA(a, w0);
    long v4 = v3;
    a = v4;
  }

  private void instruction709(int pc) {
    portRead = true;
  }

  private void instruction710(int pc) {
    int v0 = ((((((int) h & 0xFF) << 8) | ((int) l & 0xFF)) - sp()) - ((int) carry & 0xFF));
    int v1 = ((((((int) (h >>> 8) & 0xFF) << 8) | ((int) (l >>> 8) & 0xFF)) - sp()) - ((int) (carry >>> 8) & 0xFF));
    int v2 = ((((((int) (h >>> 16) & 0xFF) << 8) | ((int) (l >>> 16) & 0xFF)) - sp()) - ((int) (carry >>> 16) & 0xFF));
    int v3 = ((((((int) (h >>> 24) & 0xFF) << 8) | ((int) (l >>> 24) & 0xFF)) - sp()) - ((int) (carry >>> 24) & 0xFF));
    int v4 = ((((((int) (h >>> 32) & 0xFF) << 8) | ((int) (l >>> 32) & 0xFF)) - sp()) - ((int) (carry >>> 32) & 0xFF));
    int v5 = ((((((int) (h >>> 40) & 0xFF) << 8) | ((int) (l >>> 40) & 0xFF)) - sp()) - ((int) (carry >>> 40) & 0xFF));
    int v6 = ((((((int) (h >>> 48) & 0xFF) << 8) | ((int) (l >>> 48) & 0xFF)) - sp()) - ((int) (carry >>> 48) & 0xFF));
    int v7 = ((((((int) (h >>> 56) & 0xFF) << 8) | ((int) (l >>> 56) & 0xFF)) - sp()) - ((int) (carry >>> 56) & 0xFF));
    long v8 = (long) (((((((v0 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0))
        | (long) (((((((v1 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 8
        | (long) (((((((v2 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 16
        | (long) (((((((v3 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 24
        | (long) (((((((v4 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 32
        | (long) (((((((v5 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 40
        | (long) (((((((v6 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 48
        | (long) (((((((v7 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 56;
    long v9 = v8;
    long v10 = (long) (((v0 >> 8) & 0xFF))
        | (long) (((v1 >> 8) & 0xFF)) << 8
        | (long) (((v2 >> 8) & 0xFF)) << 16
        | (long) (((v3 >> 8) & 0xFF)) << 24
        | (long) (((v4 >> 8) & 0xFF)) << 32
        | (long) (((v5 >> 8) & 0xFF)) << 40
        | (long) (((v6 >> 8) & 0xFF)) << 48
        | (long) (((v7 >> 8) & 0xFF)) << 56;
    long v11 = v10;
    long v12 = (long) ((v0 & 0xFF))
        | (long) ((v1 & 0xFF)) << 8
        | (long) ((v2 & 0xFF)) << 16
        | (long) ((v3 & 0xFF)) << 24
        | (long) ((v4 & 0xFF)) << 32
        | (long) ((v5 & 0xFF)) << 40
        | (long) ((v6 & 0xFF)) << 48
        | (long) ((v7 & 0xFF)) << 56;
    long v13 = v12;
    carry = v9;
    h = v11;
    l = v13;
  }

  private void instruction711(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v4 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
      at3 = v4;
    } else {
      at3 = at(w1, w0);
    }
    store(at3, inEveryPlane((sp() & 0xFF)), -1L);
    int at5;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v6 = ((int) w1 & 0xFF);
      int v7 = ((int) w0 & 0xFF);
      int v8 = ((v6 << 8) | v7);
      at5 = ((v8 + 1) & 0xFFFF);
    } else {
      int v9 = pc;
      int v10 = v9;
      long high11 = 0, low11 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v12 = ((int) (w1 >>> k) & 0xFF);
        int v13 = ((int) (w0 >>> k) & 0xFF);
        int v14 = ((v12 << 8) | v13);
        int v15 = ((v14 + 1) & 0xFFFF);
        high11 |= (long) (v15 >> 8 & 0xFF) << k;
        low11 |= (long) (v15 & 0xFF) << k;
      }
      at5 = at(high11, low11);
    }
    store(at5, inEveryPlane((sp() >> 8)), -1L);
  }

  private void instruction712(int pc) {
    int v0 = ((sp() + ((((int) h & 0xFF) << 8) | ((int) l & 0xFF))) + ((int) carry & 0xFF));
    int v1 = ((sp() + ((((int) (h >>> 8) & 0xFF) << 8) | ((int) (l >>> 8) & 0xFF))) + ((int) (carry >>> 8) & 0xFF));
    int v2 = ((sp() + ((((int) (h >>> 16) & 0xFF) << 8) | ((int) (l >>> 16) & 0xFF))) + ((int) (carry >>> 16) & 0xFF));
    int v3 = ((sp() + ((((int) (h >>> 24) & 0xFF) << 8) | ((int) (l >>> 24) & 0xFF))) + ((int) (carry >>> 24) & 0xFF));
    int v4 = ((sp() + ((((int) (h >>> 32) & 0xFF) << 8) | ((int) (l >>> 32) & 0xFF))) + ((int) (carry >>> 32) & 0xFF));
    int v5 = ((sp() + ((((int) (h >>> 40) & 0xFF) << 8) | ((int) (l >>> 40) & 0xFF))) + ((int) (carry >>> 40) & 0xFF));
    int v6 = ((sp() + ((((int) (h >>> 48) & 0xFF) << 8) | ((int) (l >>> 48) & 0xFF))) + ((int) (carry >>> 48) & 0xFF));
    int v7 = ((sp() + ((((int) (h >>> 56) & 0xFF) << 8) | ((int) (l >>> 56) & 0xFF))) + ((int) (carry >>> 56) & 0xFF));
    long v8 = (long) (((((((v0 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0))
        | (long) (((((((v1 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 8
        | (long) (((((((v2 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 16
        | (long) (((((((v3 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 24
        | (long) (((((((v4 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 32
        | (long) (((((((v5 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 40
        | (long) (((((((v6 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 48
        | (long) (((((((v7 >> 3) >> 8) << 11) & 0x10000) != 0) ? 1 : 0)) << 56;
    long v9 = v8;
    long v10 = (long) (((v0 >> 8) & 0xFF))
        | (long) (((v1 >> 8) & 0xFF)) << 8
        | (long) (((v2 >> 8) & 0xFF)) << 16
        | (long) (((v3 >> 8) & 0xFF)) << 24
        | (long) (((v4 >> 8) & 0xFF)) << 32
        | (long) (((v5 >> 8) & 0xFF)) << 40
        | (long) (((v6 >> 8) & 0xFF)) << 48
        | (long) (((v7 >> 8) & 0xFF)) << 56;
    long v11 = v10;
    long v12 = (long) ((v0 & 0xFF))
        | (long) ((v1 & 0xFF)) << 8
        | (long) ((v2 & 0xFF)) << 16
        | (long) ((v3 & 0xFF)) << 24
        | (long) ((v4 & 0xFF)) << 32
        | (long) ((v5 & 0xFF)) << 40
        | (long) ((v6 & 0xFF)) << 48
        | (long) ((v7 & 0xFF)) << 56;
    long v13 = v12;
    carry = v9;
    h = v11;
    l = v13;
  }

  private void instruction713(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    int at3;
    if (d == inEveryPlane((int) d) && e == inEveryPlane((int) e)) {
      int v4 = ((((int) d & 0xFF) << 8) | ((int) e & 0xFF));
      at3 = (((v4 == de()) || alignment.takesTheMachines(de())) ? de() : v4);
    } else {
      boolean v5 = alignment.takesTheMachines(de());
      at3 = at((v5 ? inEveryPlane((de() >> 8)) : d), (v5 ? inEveryPlane((de() & 0xFF)) : e));
    }
    store(at3, w0, -1L);
    long v6 = sub(c, EVERY_PLANE, 0L);
    long v7 = borrows(c, 0L, v6);
    long v8 = sub(b, v7, 0L);
    long v9 = v8;
    long v10 = v6;
    long v11 = add(EVERY_PLANE, e, 0L);
    long v12 = borrows(v11, 0L, e);
    long v13 = add(v12, d, 0L);
    long v14 = v13;
    long v15 = v11;
    long v16 = add(EVERY_PLANE, l, 0L);
    long v17 = borrows(v16, 0L, l);
    long v18 = add(v17, h, 0L);
    long v19 = v18;
    long v20 = v16;
    b = v9;
    c = v10;
    d = v14;
    e = v15;
    h = v19;
    l = v20;
  }

  private void instruction714(int pc) {
    long v0 = sub(c, EVERY_PLANE, 0L);
    long v1 = borrows(c, 0L, v0);
    long v2 = sub(b, v1, 0L);
    long v3 = v2;
    long v4 = v0;
    long v5 = add(EVERY_PLANE, l, 0L);
    long v6 = borrows(v5, 0L, l);
    long v7 = add(v6, h, 0L);
    long v8 = v7;
    long v9 = v5;
    b = v3;
    c = v4;
    h = v8;
    l = v9;
  }

  private void instruction715(int pc) {
    portRead = true;
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    store(at0, inEveryPlane(0xFF), -1L);
    long v3 = sub(b, EVERY_PLANE, 0L);
    long v4 = v3;
    long v5 = (long) ((((((0xFF + ((int) c & 0xFF)) + 1) & 0xFF) < 0xFF) ? 1 : 0))
        | (long) ((((((0xFF + ((int) (c >>> 8) & 0xFF)) + 1) & 0xFF) < 0xFF) ? 1 : 0)) << 8
        | (long) ((((((0xFF + ((int) (c >>> 16) & 0xFF)) + 1) & 0xFF) < 0xFF) ? 1 : 0)) << 16
        | (long) ((((((0xFF + ((int) (c >>> 24) & 0xFF)) + 1) & 0xFF) < 0xFF) ? 1 : 0)) << 24
        | (long) ((((((0xFF + ((int) (c >>> 32) & 0xFF)) + 1) & 0xFF) < 0xFF) ? 1 : 0)) << 32
        | (long) ((((((0xFF + ((int) (c >>> 40) & 0xFF)) + 1) & 0xFF) < 0xFF) ? 1 : 0)) << 40
        | (long) ((((((0xFF + ((int) (c >>> 48) & 0xFF)) + 1) & 0xFF) < 0xFF) ? 1 : 0)) << 48
        | (long) ((((((0xFF + ((int) (c >>> 56) & 0xFF)) + 1) & 0xFF) < 0xFF) ? 1 : 0)) << 56;
    long v6 = v5;
    long v7 = add(EVERY_PLANE, l, 0L);
    long v8 = borrows(v7, 0L, l);
    long v9 = add(v8, h, 0L);
    long v10 = v9;
    long v11 = v7;
    b = v4;
    carry = v6;
    h = v10;
    l = v11;
  }

  private void instruction716(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = sub(b, EVERY_PLANE, 0L);
    long v4 = v3;
    long v5 = add(EVERY_PLANE, l, 0L);
    long v6 = add(w0, v5, 0L);
    long v7 = borrows(v6, w0, v5);
    long v8 = v7;
    long v9 = borrows(v5, 0L, l);
    long v10 = add(v9, h, 0L);
    long v11 = v10;
    long v12 = v5;
    b = v4;
    carry = v8;
    h = v11;
    l = v12;
  }

  private void instruction717(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    int at3;
    if (d == inEveryPlane((int) d) && e == inEveryPlane((int) e)) {
      int v4 = ((((int) d & 0xFF) << 8) | ((int) e & 0xFF));
      at3 = (((v4 == de()) || alignment.takesTheMachines(de())) ? de() : v4);
    } else {
      boolean v5 = alignment.takesTheMachines(de());
      at3 = at((v5 ? inEveryPlane((de() >> 8)) : d), (v5 ? inEveryPlane((de() & 0xFF)) : e));
    }
    store(at3, w0, -1L);
    long v6 = sub(c, EVERY_PLANE, 0L);
    long v7 = borrows(c, 0L, v6);
    long v8 = sub(b, v7, 0L);
    long v9 = v8;
    long v10 = v6;
    long v11 = sub(e, EVERY_PLANE, 0L);
    long v12 = borrows(e, 0L, v11);
    long v13 = sub(d, v12, 0L);
    long v14 = v13;
    long v15 = v11;
    long v16 = sub(l, EVERY_PLANE, 0L);
    long v17 = borrows(l, 0L, v16);
    long v18 = sub(h, v17, 0L);
    long v19 = v18;
    long v20 = v16;
    b = v9;
    c = v10;
    d = v14;
    e = v15;
    h = v19;
    l = v20;
  }

  private void instruction718(int pc) {
    long v0 = sub(c, EVERY_PLANE, 0L);
    long v1 = borrows(c, 0L, v0);
    long v2 = sub(b, v1, 0L);
    long v3 = v2;
    long v4 = v0;
    long v5 = (carry | carry);
    long v6 = sub(l, EVERY_PLANE, 0L);
    long v7 = borrows(l, 0L, v6);
    long v8 = sub(h, v7, 0L);
    long v9 = v8;
    long v10 = v6;
    b = v3;
    c = v4;
    carry = v5;
    h = v9;
    l = v10;
  }

  private void instruction719(int pc) {
    portRead = true;
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    store(at0, inEveryPlane(0xFF), -1L);
    long v3 = sub(b, EVERY_PLANE, 0L);
    long v4 = v3;
    long v5 = (long) ((((((0xFF + ((int) c & 0xFF)) + -1) & 0xFF) < 0xFF) ? 1 : 0))
        | (long) ((((((0xFF + ((int) (c >>> 8) & 0xFF)) + -1) & 0xFF) < 0xFF) ? 1 : 0)) << 8
        | (long) ((((((0xFF + ((int) (c >>> 16) & 0xFF)) + -1) & 0xFF) < 0xFF) ? 1 : 0)) << 16
        | (long) ((((((0xFF + ((int) (c >>> 24) & 0xFF)) + -1) & 0xFF) < 0xFF) ? 1 : 0)) << 24
        | (long) ((((((0xFF + ((int) (c >>> 32) & 0xFF)) + -1) & 0xFF) < 0xFF) ? 1 : 0)) << 32
        | (long) ((((((0xFF + ((int) (c >>> 40) & 0xFF)) + -1) & 0xFF) < 0xFF) ? 1 : 0)) << 40
        | (long) ((((((0xFF + ((int) (c >>> 48) & 0xFF)) + -1) & 0xFF) < 0xFF) ? 1 : 0)) << 48
        | (long) ((((((0xFF + ((int) (c >>> 56) & 0xFF)) + -1) & 0xFF) < 0xFF) ? 1 : 0)) << 56;
    long v6 = v5;
    long v7 = sub(l, EVERY_PLANE, 0L);
    long v8 = borrows(l, 0L, v7);
    long v9 = sub(h, v8, 0L);
    long v10 = v9;
    long v11 = v7;
    b = v4;
    carry = v6;
    h = v10;
    l = v11;
  }

  private void instruction720(int pc) {
    int at0;
    if (h == inEveryPlane((int) h) && l == inEveryPlane((int) l)) {
      int v1 = ((((int) h & 0xFF) << 8) | ((int) l & 0xFF));
      at0 = (((v1 == hl()) || alignment.takesTheMachines(hl())) ? hl() : v1);
    } else {
      boolean v2 = alignment.takesTheMachines(hl());
      at0 = at((v2 ? inEveryPlane((hl() >> 8)) : h), (v2 ? inEveryPlane((hl() & 0xFF)) : l));
    }
    long w0 = load(at0);
    long v3 = sub(b, EVERY_PLANE, 0L);
    long v4 = v3;
    long v5 = sub(l, EVERY_PLANE, 0L);
    long v6 = add(w0, v5, 0L);
    long v7 = borrows(v6, w0, v5);
    long v8 = v7;
    long v9 = borrows(l, 0L, v5);
    long v10 = sub(h, v9, 0L);
    long v11 = v10;
    long v12 = v5;
    b = v4;
    carry = v8;
    h = v11;
    l = v12;
  }

  private void instruction721(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    long w0 = load(v0);
    long v1 = (w0 ^ a);
    long v2 = inEveryPlane(0);
    a = v1;
    carry = v2;
  }

  private void instruction722(int pc) {
    int v0 = (pc + 3);
    int v1 = ((sp() - 2) & 0xFFFF);
    int v2 = ((v1 + 1) & 0xFFFF);
    if (!(((machineF() & 0x80) == 0x80))) store(v2, inEveryPlane(((v0 >> 8) & 0xFF)), -1L);
    int v3 = v1;
    if (!(((machineF() & 0x80) == 0x80))) store(v3, inEveryPlane((v0 & 0xFF)), -1L);
  }

  private void instruction723(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    long w0 = load(v0);
    long v1 = (w0 | a);
    long v2 = inEveryPlane(0);
    a = v1;
    carry = v2;
  }

  private void instruction724(int pc) {
    int v0 = (pc + 3);
    int v1 = ((sp() - 2) & 0xFFFF);
    int v2 = ((v1 + 1) & 0xFFFF);
    if (((machineF() & 0x80) == 0x80)) store(v2, inEveryPlane(((v0 >> 8) & 0xFF)), -1L);
    int v3 = v1;
    if (((machineF() & 0x80) == 0x80)) store(v3, inEveryPlane((v0 & 0xFF)), -1L);
  }

  private void instruction725(int pc) {
    int v0 = (((int) iyh & 0xFF) << 8);
    int v1 = ((v0 | ((int) iyl & 0xFF)) + ((((int) b & 0xFF) << 8) | ((int) c & 0xFF)));
    int v2 = (((int) (iyh >>> 8) & 0xFF) << 8);
    int v3 = ((v2 | ((int) (iyl >>> 8) & 0xFF)) + ((((int) (b >>> 8) & 0xFF) << 8) | ((int) (c >>> 8) & 0xFF)));
    int v4 = (((int) (iyh >>> 16) & 0xFF) << 8);
    int v5 = ((v4 | ((int) (iyl >>> 16) & 0xFF)) + ((((int) (b >>> 16) & 0xFF) << 8) | ((int) (c >>> 16) & 0xFF)));
    int v6 = (((int) (iyh >>> 24) & 0xFF) << 8);
    int v7 = ((v6 | ((int) (iyl >>> 24) & 0xFF)) + ((((int) (b >>> 24) & 0xFF) << 8) | ((int) (c >>> 24) & 0xFF)));
    int v8 = (((int) (iyh >>> 32) & 0xFF) << 8);
    int v9 = ((v8 | ((int) (iyl >>> 32) & 0xFF)) + ((((int) (b >>> 32) & 0xFF) << 8) | ((int) (c >>> 32) & 0xFF)));
    int v10 = (((int) (iyh >>> 40) & 0xFF) << 8);
    int v11 = ((v10 | ((int) (iyl >>> 40) & 0xFF)) + ((((int) (b >>> 40) & 0xFF) << 8) | ((int) (c >>> 40) & 0xFF)));
    int v12 = (((int) (iyh >>> 48) & 0xFF) << 8);
    int v13 = ((v12 | ((int) (iyl >>> 48) & 0xFF)) + ((((int) (b >>> 48) & 0xFF) << 8) | ((int) (c >>> 48) & 0xFF)));
    int v14 = (((int) (iyh >>> 56) & 0xFF) << 8);
    int v15 = ((v14 | ((int) (iyl >>> 56) & 0xFF)) + ((((int) (b >>> 56) & 0xFF) << 8) | ((int) (c >>> 56) & 0xFF)));
    long v16 = (long) ((((((((v0 & 0x800) >> 4) | (v1 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0))
        | (long) ((((((((v2 & 0x800) >> 4) | (v3 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 8
        | (long) ((((((((v4 & 0x800) >> 4) | (v5 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 16
        | (long) ((((((((v6 & 0x800) >> 4) | (v7 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 24
        | (long) ((((((((v8 & 0x800) >> 4) | (v9 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 32
        | (long) ((((((((v10 & 0x800) >> 4) | (v11 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 40
        | (long) ((((((((v12 & 0x800) >> 4) | (v13 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 48
        | (long) ((((((((v14 & 0x800) >> 4) | (v15 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 56;
    long v17 = v16;
    long v18 = (long) (((v1 >> 8) & 0xFF))
        | (long) (((v3 >> 8) & 0xFF)) << 8
        | (long) (((v5 >> 8) & 0xFF)) << 16
        | (long) (((v7 >> 8) & 0xFF)) << 24
        | (long) (((v9 >> 8) & 0xFF)) << 32
        | (long) (((v11 >> 8) & 0xFF)) << 40
        | (long) (((v13 >> 8) & 0xFF)) << 48
        | (long) (((v15 >> 8) & 0xFF)) << 56;
    long v19 = v18;
    long v20 = (long) ((v1 & 0xFF))
        | (long) ((v3 & 0xFF)) << 8
        | (long) ((v5 & 0xFF)) << 16
        | (long) ((v7 & 0xFF)) << 24
        | (long) ((v9 & 0xFF)) << 32
        | (long) ((v11 & 0xFF)) << 40
        | (long) ((v13 & 0xFF)) << 48
        | (long) ((v15 & 0xFF)) << 56;
    long v21 = v20;
    carry = v17;
    iyh = v19;
    iyl = v21;
  }

  private void instruction726(int pc) {
    int v0 = (((int) iyh & 0xFF) << 8);
    int v1 = ((v0 | ((int) iyl & 0xFF)) + ((((int) d & 0xFF) << 8) | ((int) e & 0xFF)));
    int v2 = (((int) (iyh >>> 8) & 0xFF) << 8);
    int v3 = ((v2 | ((int) (iyl >>> 8) & 0xFF)) + ((((int) (d >>> 8) & 0xFF) << 8) | ((int) (e >>> 8) & 0xFF)));
    int v4 = (((int) (iyh >>> 16) & 0xFF) << 8);
    int v5 = ((v4 | ((int) (iyl >>> 16) & 0xFF)) + ((((int) (d >>> 16) & 0xFF) << 8) | ((int) (e >>> 16) & 0xFF)));
    int v6 = (((int) (iyh >>> 24) & 0xFF) << 8);
    int v7 = ((v6 | ((int) (iyl >>> 24) & 0xFF)) + ((((int) (d >>> 24) & 0xFF) << 8) | ((int) (e >>> 24) & 0xFF)));
    int v8 = (((int) (iyh >>> 32) & 0xFF) << 8);
    int v9 = ((v8 | ((int) (iyl >>> 32) & 0xFF)) + ((((int) (d >>> 32) & 0xFF) << 8) | ((int) (e >>> 32) & 0xFF)));
    int v10 = (((int) (iyh >>> 40) & 0xFF) << 8);
    int v11 = ((v10 | ((int) (iyl >>> 40) & 0xFF)) + ((((int) (d >>> 40) & 0xFF) << 8) | ((int) (e >>> 40) & 0xFF)));
    int v12 = (((int) (iyh >>> 48) & 0xFF) << 8);
    int v13 = ((v12 | ((int) (iyl >>> 48) & 0xFF)) + ((((int) (d >>> 48) & 0xFF) << 8) | ((int) (e >>> 48) & 0xFF)));
    int v14 = (((int) (iyh >>> 56) & 0xFF) << 8);
    int v15 = ((v14 | ((int) (iyl >>> 56) & 0xFF)) + ((((int) (d >>> 56) & 0xFF) << 8) | ((int) (e >>> 56) & 0xFF)));
    long v16 = (long) ((((((((v0 & 0x800) >> 4) | (v1 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0))
        | (long) ((((((((v2 & 0x800) >> 4) | (v3 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 8
        | (long) ((((((((v4 & 0x800) >> 4) | (v5 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 16
        | (long) ((((((((v6 & 0x800) >> 4) | (v7 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 24
        | (long) ((((((((v8 & 0x800) >> 4) | (v9 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 32
        | (long) ((((((((v10 & 0x800) >> 4) | (v11 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 40
        | (long) ((((((((v12 & 0x800) >> 4) | (v13 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 48
        | (long) ((((((((v14 & 0x800) >> 4) | (v15 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 56;
    long v17 = v16;
    long v18 = (long) (((v1 >> 8) & 0xFF))
        | (long) (((v3 >> 8) & 0xFF)) << 8
        | (long) (((v5 >> 8) & 0xFF)) << 16
        | (long) (((v7 >> 8) & 0xFF)) << 24
        | (long) (((v9 >> 8) & 0xFF)) << 32
        | (long) (((v11 >> 8) & 0xFF)) << 40
        | (long) (((v13 >> 8) & 0xFF)) << 48
        | (long) (((v15 >> 8) & 0xFF)) << 56;
    long v19 = v18;
    long v20 = (long) ((v1 & 0xFF))
        | (long) ((v3 & 0xFF)) << 8
        | (long) ((v5 & 0xFF)) << 16
        | (long) ((v7 & 0xFF)) << 24
        | (long) ((v9 & 0xFF)) << 32
        | (long) ((v11 & 0xFF)) << 40
        | (long) ((v13 & 0xFF)) << 48
        | (long) ((v15 & 0xFF)) << 56;
    long v21 = v20;
    carry = v17;
    iyh = v19;
    iyl = v21;
  }

  private void instruction727(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    long v3 = w1;
    long v4 = w0;
    iyh = v3;
    iyl = v4;
  }

  private void instruction728(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v4 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
      at3 = v4;
    } else {
      at3 = at(w1, w0);
    }
    store(at3, iyl, -1L);
    int at5;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v6 = ((int) w1 & 0xFF);
      int v7 = ((int) w0 & 0xFF);
      int v8 = ((v6 << 8) | v7);
      at5 = ((v8 + 1) & 0xFFFF);
    } else {
      int v9 = pc;
      int v10 = v9;
      long high11 = 0, low11 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v12 = ((int) (w1 >>> k) & 0xFF);
        int v13 = ((int) (w0 >>> k) & 0xFF);
        int v14 = ((v12 << 8) | v13);
        int v15 = ((v14 + 1) & 0xFFFF);
        high11 |= (long) (v15 >> 8 & 0xFF) << k;
        low11 |= (long) (v15 & 0xFF) << k;
      }
      at5 = at(high11, low11);
    }
    store(at5, iyh, -1L);
  }

  private void instruction729(int pc) {
    int v0 = (((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF)) + 1);
    int v1 = (((((int) (iyh >>> 8) & 0xFF) << 8) | ((int) (iyl >>> 8) & 0xFF)) + 1);
    int v2 = (((((int) (iyh >>> 16) & 0xFF) << 8) | ((int) (iyl >>> 16) & 0xFF)) + 1);
    int v3 = (((((int) (iyh >>> 24) & 0xFF) << 8) | ((int) (iyl >>> 24) & 0xFF)) + 1);
    int v4 = (((((int) (iyh >>> 32) & 0xFF) << 8) | ((int) (iyl >>> 32) & 0xFF)) + 1);
    int v5 = (((((int) (iyh >>> 40) & 0xFF) << 8) | ((int) (iyl >>> 40) & 0xFF)) + 1);
    int v6 = (((((int) (iyh >>> 48) & 0xFF) << 8) | ((int) (iyl >>> 48) & 0xFF)) + 1);
    int v7 = (((((int) (iyh >>> 56) & 0xFF) << 8) | ((int) (iyl >>> 56) & 0xFF)) + 1);
    long v8 = (long) (((v0 >> 8) & 0xFF))
        | (long) (((v1 >> 8) & 0xFF)) << 8
        | (long) (((v2 >> 8) & 0xFF)) << 16
        | (long) (((v3 >> 8) & 0xFF)) << 24
        | (long) (((v4 >> 8) & 0xFF)) << 32
        | (long) (((v5 >> 8) & 0xFF)) << 40
        | (long) (((v6 >> 8) & 0xFF)) << 48
        | (long) (((v7 >> 8) & 0xFF)) << 56;
    long v9 = v8;
    long v10 = add(EVERY_PLANE, iyl, 0L);
    long v11 = v10;
    iyh = v9;
    iyl = v11;
  }

  private void instruction730(int pc) {
    long v0 = add(EVERY_PLANE, iyh, 0L);
    long v1 = v0;
    iyh = v1;
  }

  private void instruction731(int pc) {
    long v0 = sub(iyh, EVERY_PLANE, 0L);
    long v1 = v0;
    iyh = v1;
  }

  private void instruction732(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = w0;
    iyh = v1;
  }

  private void instruction733(int pc) {
    long v0 = borrows(iyh, iyh, iyh);
    long v1 = v0;
    long v2 = borrows(v0, iyl, v0);
    long v3 = add(iyh, iyh, v2);
    long v4 = v3;
    long v5 = add(iyl, iyl, 0L);
    long v6 = v5;
    carry = v1;
    iyh = v4;
    iyl = v6;
  }

  private void instruction734(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    int v1 = v0;
    long w0 = load(v1);
    int v2 = ((v0 + 1) & 0xFFFF);
    long w1 = load(v2);
    int at3;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v4 = ((((int) w1 & 0xFF) << 8) | ((int) w0 & 0xFF));
      at3 = v4;
    } else {
      at3 = at(w1, w0);
    }
    long w2 = load(at3);
    int at5;
    if (w1 == inEveryPlane((int) w1) && w0 == inEveryPlane((int) w0)) {
      int v6 = ((int) w1 & 0xFF);
      int v7 = ((int) w0 & 0xFF);
      int v8 = ((v6 << 8) | v7);
      at5 = ((v8 + 1) & 0xFFFF);
    } else {
      int v9 = pc;
      int v10 = v9;
      long high11 = 0, low11 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v12 = ((int) (w1 >>> k) & 0xFF);
        int v13 = ((int) (w0 >>> k) & 0xFF);
        int v14 = ((v12 << 8) | v13);
        int v15 = ((v14 + 1) & 0xFFFF);
        high11 |= (long) (v15 >> 8 & 0xFF) << k;
        low11 |= (long) (v15 & 0xFF) << k;
      }
      at5 = at(high11, low11);
    }
    long w3 = load(at5);
    long v16 = w3;
    long v17 = w2;
    iyh = v16;
    iyl = v17;
  }

  private void instruction735(int pc) {
    int v0 = (((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF)) - 1);
    int v1 = (((((int) (iyh >>> 8) & 0xFF) << 8) | ((int) (iyl >>> 8) & 0xFF)) - 1);
    int v2 = (((((int) (iyh >>> 16) & 0xFF) << 8) | ((int) (iyl >>> 16) & 0xFF)) - 1);
    int v3 = (((((int) (iyh >>> 24) & 0xFF) << 8) | ((int) (iyl >>> 24) & 0xFF)) - 1);
    int v4 = (((((int) (iyh >>> 32) & 0xFF) << 8) | ((int) (iyl >>> 32) & 0xFF)) - 1);
    int v5 = (((((int) (iyh >>> 40) & 0xFF) << 8) | ((int) (iyl >>> 40) & 0xFF)) - 1);
    int v6 = (((((int) (iyh >>> 48) & 0xFF) << 8) | ((int) (iyl >>> 48) & 0xFF)) - 1);
    int v7 = (((((int) (iyh >>> 56) & 0xFF) << 8) | ((int) (iyl >>> 56) & 0xFF)) - 1);
    long v8 = (long) (((v0 >> 8) & 0xFF))
        | (long) (((v1 >> 8) & 0xFF)) << 8
        | (long) (((v2 >> 8) & 0xFF)) << 16
        | (long) (((v3 >> 8) & 0xFF)) << 24
        | (long) (((v4 >> 8) & 0xFF)) << 32
        | (long) (((v5 >> 8) & 0xFF)) << 40
        | (long) (((v6 >> 8) & 0xFF)) << 48
        | (long) (((v7 >> 8) & 0xFF)) << 56;
    long v9 = v8;
    long v10 = sub(iyl, EVERY_PLANE, 0L);
    long v11 = v10;
    iyh = v9;
    iyl = v11;
  }

  private void instruction736(int pc) {
    long v0 = add(EVERY_PLANE, iyl, 0L);
    long v1 = v0;
    iyl = v1;
  }

  private void instruction737(int pc) {
    long v0 = sub(iyl, EVERY_PLANE, 0L);
    long v1 = v0;
    iyl = v1;
  }

  private void instruction738(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    long v1 = w0;
    iyl = v1;
  }

  private void instruction739(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(EVERY_PLANE, w1, 0L);
    store(at1, v12, -1L);
  }

  private void instruction740(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = sub(w1, EVERY_PLANE, 0L);
    store(at1, v12, -1L);
  }

  private void instruction741(int pc) {
    int v0 = ((pc + 3) & 0xFFFF);
    long w0 = load(v0);
    int v1 = ((pc + 2) & 0xFFFF);
    long w1 = load(v1);
    int at2;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w1 == inEveryPlane((int) w1)) {
      int v3 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at2 = (((((v3 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v3) + ((((int) w1 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w1 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high8 |= (long) (v10 >> 8 & 0xFF) << k;
        low8 |= (long) (v10 & 0xFF) << k;
      }
      at2 = at(high8, low8);
    }
    store(at2, w0, -1L);
  }

  private void instruction742(int pc) {
    int v0 = (((int) iyh & 0xFF) << 8);
    int v1 = ((v0 | ((int) iyl & 0xFF)) + sp());
    int v2 = (((int) (iyh >>> 8) & 0xFF) << 8);
    int v3 = ((v2 | ((int) (iyl >>> 8) & 0xFF)) + sp());
    int v4 = (((int) (iyh >>> 16) & 0xFF) << 8);
    int v5 = ((v4 | ((int) (iyl >>> 16) & 0xFF)) + sp());
    int v6 = (((int) (iyh >>> 24) & 0xFF) << 8);
    int v7 = ((v6 | ((int) (iyl >>> 24) & 0xFF)) + sp());
    int v8 = (((int) (iyh >>> 32) & 0xFF) << 8);
    int v9 = ((v8 | ((int) (iyl >>> 32) & 0xFF)) + sp());
    int v10 = (((int) (iyh >>> 40) & 0xFF) << 8);
    int v11 = ((v10 | ((int) (iyl >>> 40) & 0xFF)) + sp());
    int v12 = (((int) (iyh >>> 48) & 0xFF) << 8);
    int v13 = ((v12 | ((int) (iyl >>> 48) & 0xFF)) + sp());
    int v14 = (((int) (iyh >>> 56) & 0xFF) << 8);
    int v15 = ((v14 | ((int) (iyl >>> 56) & 0xFF)) + sp());
    long v16 = (long) ((((((((v0 & 0x800) >> 4) | (v1 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0))
        | (long) ((((((((v2 & 0x800) >> 4) | (v3 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 8
        | (long) ((((((((v4 & 0x800) >> 4) | (v5 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 16
        | (long) ((((((((v6 & 0x800) >> 4) | (v7 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 24
        | (long) ((((((((v8 & 0x800) >> 4) | (v9 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 32
        | (long) ((((((((v10 & 0x800) >> 4) | (v11 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 40
        | (long) ((((((((v12 & 0x800) >> 4) | (v13 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 48
        | (long) ((((((((v14 & 0x800) >> 4) | (v15 >> 11)) << 11) & 0x10000) != 0) ? 1 : 0)) << 56;
    long v17 = v16;
    long v18 = (long) (((v1 >> 8) & 0xFF))
        | (long) (((v3 >> 8) & 0xFF)) << 8
        | (long) (((v5 >> 8) & 0xFF)) << 16
        | (long) (((v7 >> 8) & 0xFF)) << 24
        | (long) (((v9 >> 8) & 0xFF)) << 32
        | (long) (((v11 >> 8) & 0xFF)) << 40
        | (long) (((v13 >> 8) & 0xFF)) << 48
        | (long) (((v15 >> 8) & 0xFF)) << 56;
    long v19 = v18;
    long v20 = (long) ((v1 & 0xFF))
        | (long) ((v3 & 0xFF)) << 8
        | (long) ((v5 & 0xFF)) << 16
        | (long) ((v7 & 0xFF)) << 24
        | (long) ((v9 & 0xFF)) << 32
        | (long) ((v11 & 0xFF)) << 40
        | (long) ((v13 & 0xFF)) << 48
        | (long) ((v15 & 0xFF)) << 56;
    long v21 = v20;
    carry = v17;
    iyh = v19;
    iyl = v21;
  }

  private void instruction743(int pc) {
    long v0 = iyh;
    b = v0;
  }

  private void instruction744(int pc) {
    long v0 = iyl;
    b = v0;
  }

  private void instruction745(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = w1;
    b = v10;
  }

  private void instruction746(int pc) {
    long v0 = iyh;
    c = v0;
  }

  private void instruction747(int pc) {
    long v0 = iyl;
    c = v0;
  }

  private void instruction748(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = w1;
    c = v10;
  }

  private void instruction749(int pc) {
    long v0 = iyh;
    d = v0;
  }

  private void instruction750(int pc) {
    long v0 = iyl;
    d = v0;
  }

  private void instruction751(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = w1;
    d = v10;
  }

  private void instruction752(int pc) {
    long v0 = iyh;
    e = v0;
  }

  private void instruction753(int pc) {
    long v0 = iyl;
    e = v0;
  }

  private void instruction754(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = w1;
    e = v10;
  }

  private void instruction755(int pc) {
    long v0 = b;
    iyh = v0;
  }

  private void instruction756(int pc) {
    long v0 = c;
    iyh = v0;
  }

  private void instruction757(int pc) {
    long v0 = d;
    iyh = v0;
  }

  private void instruction758(int pc) {
    long v0 = e;
    iyh = v0;
  }

  private void instruction759(int pc) {
    long v0 = iyl;
    iyh = v0;
  }

  private void instruction760(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = w1;
    h = v10;
  }

  private void instruction761(int pc) {
    long v0 = a;
    iyh = v0;
  }

  private void instruction762(int pc) {
    long v0 = b;
    iyl = v0;
  }

  private void instruction763(int pc) {
    long v0 = c;
    iyl = v0;
  }

  private void instruction764(int pc) {
    long v0 = d;
    iyl = v0;
  }

  private void instruction765(int pc) {
    long v0 = e;
    iyl = v0;
  }

  private void instruction766(int pc) {
    long v0 = iyh;
    iyl = v0;
  }

  private void instruction767(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = w1;
    l = v10;
  }

  private void instruction768(int pc) {
    long v0 = a;
    iyl = v0;
  }

  private void instruction769(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    store(at1, b, -1L);
  }

  private void instruction770(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    store(at1, c, -1L);
  }

  private void instruction771(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    store(at1, d, -1L);
  }

  private void instruction772(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    store(at1, e, -1L);
  }

  private void instruction773(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    store(at1, h, -1L);
  }

  private void instruction774(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    store(at1, l, -1L);
  }

  private void instruction775(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    store(at1, a, -1L);
  }

  private void instruction776(int pc) {
    long v0 = iyh;
    a = v0;
  }

  private void instruction777(int pc) {
    long v0 = iyl;
    a = v0;
  }

  private void instruction778(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = w1;
    a = v10;
  }

  private void instruction779(int pc) {
    int v0 = ((((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF)) >> 8) + ((int) a & 0xFF));
    int v1 = ((((((int) (iyh >>> 8) & 0xFF) << 8) | ((int) (iyl >>> 8) & 0xFF)) >> 8) + ((int) (a >>> 8) & 0xFF));
    int v2 = ((((((int) (iyh >>> 16) & 0xFF) << 8) | ((int) (iyl >>> 16) & 0xFF)) >> 8) + ((int) (a >>> 16) & 0xFF));
    int v3 = ((((((int) (iyh >>> 24) & 0xFF) << 8) | ((int) (iyl >>> 24) & 0xFF)) >> 8) + ((int) (a >>> 24) & 0xFF));
    int v4 = ((((((int) (iyh >>> 32) & 0xFF) << 8) | ((int) (iyl >>> 32) & 0xFF)) >> 8) + ((int) (a >>> 32) & 0xFF));
    int v5 = ((((((int) (iyh >>> 40) & 0xFF) << 8) | ((int) (iyl >>> 40) & 0xFF)) >> 8) + ((int) (a >>> 40) & 0xFF));
    int v6 = ((((((int) (iyh >>> 48) & 0xFF) << 8) | ((int) (iyl >>> 48) & 0xFF)) >> 8) + ((int) (a >>> 48) & 0xFF));
    int v7 = ((((((int) (iyh >>> 56) & 0xFF) << 8) | ((int) (iyl >>> 56) & 0xFF)) >> 8) + ((int) (a >>> 56) & 0xFF));
    long v8 = (long) ((v0 & 0xFF))
        | (long) ((v1 & 0xFF)) << 8
        | (long) ((v2 & 0xFF)) << 16
        | (long) ((v3 & 0xFF)) << 24
        | (long) ((v4 & 0xFF)) << 32
        | (long) ((v5 & 0xFF)) << 40
        | (long) ((v6 & 0xFF)) << 48
        | (long) ((v7 & 0xFF)) << 56;
    long v9 = v8;
    long v10 = (long) ((((v0 & 0x100) != 0) ? 1 : 0))
        | (long) ((((v1 & 0x100) != 0) ? 1 : 0)) << 8
        | (long) ((((v2 & 0x100) != 0) ? 1 : 0)) << 16
        | (long) ((((v3 & 0x100) != 0) ? 1 : 0)) << 24
        | (long) ((((v4 & 0x100) != 0) ? 1 : 0)) << 32
        | (long) ((((v5 & 0x100) != 0) ? 1 : 0)) << 40
        | (long) ((((v6 & 0x100) != 0) ? 1 : 0)) << 48
        | (long) ((((v7 & 0x100) != 0) ? 1 : 0)) << 56;
    long v11 = v10;
    a = v9;
    carry = v11;
  }

  private void instruction780(int pc) {
    long v0 = add(a, iyl, 0L);
    long v1 = v0;
    long v2 = borrows(v0, a, iyl);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction781(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = add(a, w1, 0L);
    long v11 = v10;
    long v12 = borrows(v10, a, w1);
    long v13 = v12;
    a = v11;
    carry = v13;
  }

  private void instruction782(int pc) {
    int v0 = ((((int) a & 0xFF) + (((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF)) >> 8)) + ((int) carry & 0xFF));
    int v1 = ((((int) (a >>> 8) & 0xFF) + (((((int) (iyh >>> 8) & 0xFF) << 8) | ((int) (iyl >>> 8) & 0xFF)) >> 8)) + ((int) (carry >>> 8) & 0xFF));
    int v2 = ((((int) (a >>> 16) & 0xFF) + (((((int) (iyh >>> 16) & 0xFF) << 8) | ((int) (iyl >>> 16) & 0xFF)) >> 8)) + ((int) (carry >>> 16) & 0xFF));
    int v3 = ((((int) (a >>> 24) & 0xFF) + (((((int) (iyh >>> 24) & 0xFF) << 8) | ((int) (iyl >>> 24) & 0xFF)) >> 8)) + ((int) (carry >>> 24) & 0xFF));
    int v4 = ((((int) (a >>> 32) & 0xFF) + (((((int) (iyh >>> 32) & 0xFF) << 8) | ((int) (iyl >>> 32) & 0xFF)) >> 8)) + ((int) (carry >>> 32) & 0xFF));
    int v5 = ((((int) (a >>> 40) & 0xFF) + (((((int) (iyh >>> 40) & 0xFF) << 8) | ((int) (iyl >>> 40) & 0xFF)) >> 8)) + ((int) (carry >>> 40) & 0xFF));
    int v6 = ((((int) (a >>> 48) & 0xFF) + (((((int) (iyh >>> 48) & 0xFF) << 8) | ((int) (iyl >>> 48) & 0xFF)) >> 8)) + ((int) (carry >>> 48) & 0xFF));
    int v7 = ((((int) (a >>> 56) & 0xFF) + (((((int) (iyh >>> 56) & 0xFF) << 8) | ((int) (iyl >>> 56) & 0xFF)) >> 8)) + ((int) (carry >>> 56) & 0xFF));
    long v8 = (long) ((v0 & 0xFF))
        | (long) ((v1 & 0xFF)) << 8
        | (long) ((v2 & 0xFF)) << 16
        | (long) ((v3 & 0xFF)) << 24
        | (long) ((v4 & 0xFF)) << 32
        | (long) ((v5 & 0xFF)) << 40
        | (long) ((v6 & 0xFF)) << 48
        | (long) ((v7 & 0xFF)) << 56;
    long v9 = v8;
    long v10 = (long) ((((v0 & 0x100) != 0) ? 1 : 0))
        | (long) ((((v1 & 0x100) != 0) ? 1 : 0)) << 8
        | (long) ((((v2 & 0x100) != 0) ? 1 : 0)) << 16
        | (long) ((((v3 & 0x100) != 0) ? 1 : 0)) << 24
        | (long) ((((v4 & 0x100) != 0) ? 1 : 0)) << 32
        | (long) ((((v5 & 0x100) != 0) ? 1 : 0)) << 40
        | (long) ((((v6 & 0x100) != 0) ? 1 : 0)) << 48
        | (long) ((((v7 & 0x100) != 0) ? 1 : 0)) << 56;
    long v11 = v10;
    a = v9;
    carry = v11;
  }

  private void instruction783(int pc) {
    long v0 = add(iyl, a, carry);
    long v1 = v0;
    long v2 = borrows(v0, iyl, a);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction784(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = add(w1, a, carry);
    long v11 = v10;
    long v12 = borrows(v10, w1, a);
    long v13 = v12;
    a = v11;
    carry = v13;
  }

  private void instruction785(int pc) {
    int v0 = (((int) a & 0xFF) - (((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF)) >> 8));
    int v1 = (((int) (a >>> 8) & 0xFF) - (((((int) (iyh >>> 8) & 0xFF) << 8) | ((int) (iyl >>> 8) & 0xFF)) >> 8));
    int v2 = (((int) (a >>> 16) & 0xFF) - (((((int) (iyh >>> 16) & 0xFF) << 8) | ((int) (iyl >>> 16) & 0xFF)) >> 8));
    int v3 = (((int) (a >>> 24) & 0xFF) - (((((int) (iyh >>> 24) & 0xFF) << 8) | ((int) (iyl >>> 24) & 0xFF)) >> 8));
    int v4 = (((int) (a >>> 32) & 0xFF) - (((((int) (iyh >>> 32) & 0xFF) << 8) | ((int) (iyl >>> 32) & 0xFF)) >> 8));
    int v5 = (((int) (a >>> 40) & 0xFF) - (((((int) (iyh >>> 40) & 0xFF) << 8) | ((int) (iyl >>> 40) & 0xFF)) >> 8));
    int v6 = (((int) (a >>> 48) & 0xFF) - (((((int) (iyh >>> 48) & 0xFF) << 8) | ((int) (iyl >>> 48) & 0xFF)) >> 8));
    int v7 = (((int) (a >>> 56) & 0xFF) - (((((int) (iyh >>> 56) & 0xFF) << 8) | ((int) (iyl >>> 56) & 0xFF)) >> 8));
    long v8 = (long) ((v0 & 0xFF))
        | (long) ((v1 & 0xFF)) << 8
        | (long) ((v2 & 0xFF)) << 16
        | (long) ((v3 & 0xFF)) << 24
        | (long) ((v4 & 0xFF)) << 32
        | (long) ((v5 & 0xFF)) << 40
        | (long) ((v6 & 0xFF)) << 48
        | (long) ((v7 & 0xFF)) << 56;
    long v9 = v8;
    long v10 = (long) ((((v0 & 0x100) != 0) ? 1 : 0))
        | (long) ((((v1 & 0x100) != 0) ? 1 : 0)) << 8
        | (long) ((((v2 & 0x100) != 0) ? 1 : 0)) << 16
        | (long) ((((v3 & 0x100) != 0) ? 1 : 0)) << 24
        | (long) ((((v4 & 0x100) != 0) ? 1 : 0)) << 32
        | (long) ((((v5 & 0x100) != 0) ? 1 : 0)) << 40
        | (long) ((((v6 & 0x100) != 0) ? 1 : 0)) << 48
        | (long) ((((v7 & 0x100) != 0) ? 1 : 0)) << 56;
    long v11 = v10;
    a = v9;
    carry = v11;
  }

  private void instruction786(int pc) {
    long v0 = sub(a, iyl, 0L);
    long v1 = v0;
    long v2 = borrows(a, iyl, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction787(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = sub(a, w1, 0L);
    long v11 = v10;
    long v12 = borrows(a, w1, v10);
    long v13 = v12;
    a = v11;
    carry = v13;
  }

  private void instruction788(int pc) {
    int v0 = ((((int) a & 0xFF) - (((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF)) >> 8)) - ((int) carry & 0xFF));
    int v1 = ((((int) (a >>> 8) & 0xFF) - (((((int) (iyh >>> 8) & 0xFF) << 8) | ((int) (iyl >>> 8) & 0xFF)) >> 8)) - ((int) (carry >>> 8) & 0xFF));
    int v2 = ((((int) (a >>> 16) & 0xFF) - (((((int) (iyh >>> 16) & 0xFF) << 8) | ((int) (iyl >>> 16) & 0xFF)) >> 8)) - ((int) (carry >>> 16) & 0xFF));
    int v3 = ((((int) (a >>> 24) & 0xFF) - (((((int) (iyh >>> 24) & 0xFF) << 8) | ((int) (iyl >>> 24) & 0xFF)) >> 8)) - ((int) (carry >>> 24) & 0xFF));
    int v4 = ((((int) (a >>> 32) & 0xFF) - (((((int) (iyh >>> 32) & 0xFF) << 8) | ((int) (iyl >>> 32) & 0xFF)) >> 8)) - ((int) (carry >>> 32) & 0xFF));
    int v5 = ((((int) (a >>> 40) & 0xFF) - (((((int) (iyh >>> 40) & 0xFF) << 8) | ((int) (iyl >>> 40) & 0xFF)) >> 8)) - ((int) (carry >>> 40) & 0xFF));
    int v6 = ((((int) (a >>> 48) & 0xFF) - (((((int) (iyh >>> 48) & 0xFF) << 8) | ((int) (iyl >>> 48) & 0xFF)) >> 8)) - ((int) (carry >>> 48) & 0xFF));
    int v7 = ((((int) (a >>> 56) & 0xFF) - (((((int) (iyh >>> 56) & 0xFF) << 8) | ((int) (iyl >>> 56) & 0xFF)) >> 8)) - ((int) (carry >>> 56) & 0xFF));
    long v8 = (long) ((v0 & 0xFF))
        | (long) ((v1 & 0xFF)) << 8
        | (long) ((v2 & 0xFF)) << 16
        | (long) ((v3 & 0xFF)) << 24
        | (long) ((v4 & 0xFF)) << 32
        | (long) ((v5 & 0xFF)) << 40
        | (long) ((v6 & 0xFF)) << 48
        | (long) ((v7 & 0xFF)) << 56;
    long v9 = v8;
    long v10 = (long) ((((v0 & 0x100) != 0) ? 1 : 0))
        | (long) ((((v1 & 0x100) != 0) ? 1 : 0)) << 8
        | (long) ((((v2 & 0x100) != 0) ? 1 : 0)) << 16
        | (long) ((((v3 & 0x100) != 0) ? 1 : 0)) << 24
        | (long) ((((v4 & 0x100) != 0) ? 1 : 0)) << 32
        | (long) ((((v5 & 0x100) != 0) ? 1 : 0)) << 40
        | (long) ((((v6 & 0x100) != 0) ? 1 : 0)) << 48
        | (long) ((((v7 & 0x100) != 0) ? 1 : 0)) << 56;
    long v11 = v10;
    a = v9;
    carry = v11;
  }

  private void instruction789(int pc) {
    long v0 = sub(a, iyl, carry);
    long v1 = v0;
    long v2 = borrows(a, iyl, v0);
    long v3 = v2;
    a = v1;
    carry = v3;
  }

  private void instruction790(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = sub(a, w1, carry);
    long v11 = v10;
    long v12 = borrows(a, w1, v10);
    long v13 = v12;
    a = v11;
    carry = v13;
  }

  private void instruction791(int pc) {
    long v0 = (iyh & a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction792(int pc) {
    long v0 = (iyl & a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction793(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = (w1 & a);
    long v11 = inEveryPlane(0);
    a = v10;
    carry = v11;
  }

  private void instruction794(int pc) {
    long v0 = (iyh ^ a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction795(int pc) {
    long v0 = (iyl ^ a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction796(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = (w1 ^ a);
    long v11 = inEveryPlane(0);
    a = v10;
    carry = v11;
  }

  private void instruction797(int pc) {
    long v0 = (iyh | a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction798(int pc) {
    long v0 = (iyl | a);
    long v1 = inEveryPlane(0);
    a = v0;
    carry = v1;
  }

  private void instruction799(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = (w1 | a);
    long v11 = inEveryPlane(0);
    a = v10;
    carry = v11;
  }

  private void instruction800(int pc) {
    long v0 = (long) (((((((int) a & 0xFF) - (((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF)) >> 8)) & 0x100) != 0) ? 1 : 0))
        | (long) (((((((int) (a >>> 8) & 0xFF) - (((((int) (iyh >>> 8) & 0xFF) << 8) | ((int) (iyl >>> 8) & 0xFF)) >> 8)) & 0x100) != 0) ? 1 : 0)) << 8
        | (long) (((((((int) (a >>> 16) & 0xFF) - (((((int) (iyh >>> 16) & 0xFF) << 8) | ((int) (iyl >>> 16) & 0xFF)) >> 8)) & 0x100) != 0) ? 1 : 0)) << 16
        | (long) (((((((int) (a >>> 24) & 0xFF) - (((((int) (iyh >>> 24) & 0xFF) << 8) | ((int) (iyl >>> 24) & 0xFF)) >> 8)) & 0x100) != 0) ? 1 : 0)) << 24
        | (long) (((((((int) (a >>> 32) & 0xFF) - (((((int) (iyh >>> 32) & 0xFF) << 8) | ((int) (iyl >>> 32) & 0xFF)) >> 8)) & 0x100) != 0) ? 1 : 0)) << 32
        | (long) (((((((int) (a >>> 40) & 0xFF) - (((((int) (iyh >>> 40) & 0xFF) << 8) | ((int) (iyl >>> 40) & 0xFF)) >> 8)) & 0x100) != 0) ? 1 : 0)) << 40
        | (long) (((((((int) (a >>> 48) & 0xFF) - (((((int) (iyh >>> 48) & 0xFF) << 8) | ((int) (iyl >>> 48) & 0xFF)) >> 8)) & 0x100) != 0) ? 1 : 0)) << 48
        | (long) (((((((int) (a >>> 56) & 0xFF) - (((((int) (iyh >>> 56) & 0xFF) << 8) | ((int) (iyl >>> 56) & 0xFF)) >> 8)) & 0x100) != 0) ? 1 : 0)) << 56;
    long v1 = v0;
    carry = v1;
  }

  private void instruction801(int pc) {
    long v0 = sub(a, iyl, 0L);
    long v1 = borrows(a, iyl, v0);
    long v2 = v1;
    carry = v2;
  }

  private void instruction802(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      at1 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
    } else {
      int v3 = iy();
      boolean v4 = alignment.takesTheMachines(v3);
      int v5 = v3;
      int v6 = pc;
      long high7 = 0, low7 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v8 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v9 = (((((v8 == v5) || v4) ? v5 : v8) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        high7 |= (long) (v9 >> 8 & 0xFF) << k;
        low7 |= (long) (v9 & 0xFF) << k;
      }
      at1 = at(high7, low7);
    }
    long w1 = load(at1);
    long v10 = sub(a, w1, 0L);
    long v11 = borrows(a, w1, v10);
    long v12 = v11;
    carry = v12;
  }

  private void instruction803(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = add(w1, w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = borrows(v13, w1, v13);
    long v16 = v15;
    b = v14;
    carry = v16;
  }

  private void instruction804(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = add(w1, w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = borrows(v13, w1, v13);
    long v16 = v15;
    c = v14;
    carry = v16;
  }

  private void instruction805(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = add(w1, w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = borrows(v13, w1, v13);
    long v16 = v15;
    d = v14;
    carry = v16;
  }

  private void instruction806(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = add(w1, w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = borrows(v13, w1, v13);
    long v16 = v15;
    e = v14;
    carry = v16;
  }

  private void instruction807(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = add(w1, w1, v12);
    store(at1, v13, -1L);
    long v14 = borrows(v13, w1, v13);
    long v15 = v14;
    long v16 = v13;
    carry = v15;
    h = v16;
  }

  private void instruction808(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = add(w1, w1, v12);
    store(at1, v13, -1L);
    long v14 = borrows(v13, w1, v13);
    long v15 = v14;
    long v16 = v13;
    carry = v15;
    l = v16;
  }

  private void instruction809(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = add(w1, w1, v12);
    store(at1, v13, -1L);
    long v14 = borrows(v13, w1, v13);
    long v15 = v14;
    carry = v15;
  }

  private void instruction810(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = add(w1, w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = borrows(v13, w1, v13);
    long v16 = v15;
    a = v14;
    carry = v16;
  }

  private void instruction811(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = bottom(w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    b = v14;
    carry = v15;
  }

  private void instruction812(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = bottom(w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    c = v14;
    carry = v15;
  }

  private void instruction813(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = bottom(w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    d = v14;
    carry = v15;
  }

  private void instruction814(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = bottom(w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    e = v14;
    carry = v15;
  }

  private void instruction815(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = bottom(w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = (w1 & inEveryPlane(1));
    long v15 = v13;
    carry = v14;
    h = v15;
  }

  private void instruction816(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = bottom(w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = (w1 & inEveryPlane(1));
    long v15 = v13;
    carry = v14;
    l = v15;
  }

  private void instruction817(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = bottom(w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = (w1 & inEveryPlane(1));
    carry = v14;
  }

  private void instruction818(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = bottom(w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    a = v14;
    carry = v15;
  }

  private void instruction819(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    b = v13;
    carry = v17;
  }

  private void instruction820(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    c = v13;
    carry = v17;
  }

  private void instruction821(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    d = v13;
    carry = v17;
  }

  private void instruction822(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    e = v13;
    carry = v17;
  }

  private void instruction823(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, carry);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    long v17 = v12;
    carry = v16;
    h = v17;
  }

  private void instruction824(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, carry);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    long v17 = v12;
    carry = v16;
    l = v17;
  }

  private void instruction825(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, carry);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    carry = v16;
  }

  private void instruction826(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    a = v13;
    carry = v17;
  }

  private void instruction827(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    b = v13;
    carry = v14;
  }

  private void instruction828(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    c = v13;
    carry = v14;
  }

  private void instruction829(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    d = v13;
    carry = v14;
  }

  private void instruction830(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    e = v13;
    carry = v14;
  }

  private void instruction831(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, carry);
    store(at1, v12, -1L);
    long v13 = (w1 & inEveryPlane(1));
    long v14 = v12;
    carry = v13;
    h = v14;
  }

  private void instruction832(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, carry);
    store(at1, v12, -1L);
    long v13 = (w1 & inEveryPlane(1));
    long v14 = v12;
    carry = v13;
    l = v14;
  }

  private void instruction833(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, carry);
    store(at1, v12, -1L);
    long v13 = (w1 & inEveryPlane(1));
    carry = v13;
  }

  private void instruction834(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, carry);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    a = v13;
    carry = v14;
  }

  private void instruction835(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    b = v13;
    carry = v17;
  }

  private void instruction836(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    c = v13;
    carry = v17;
  }

  private void instruction837(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    d = v13;
    carry = v17;
  }

  private void instruction838(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    e = v13;
    carry = v17;
  }

  private void instruction839(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, 0L);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    long v17 = v12;
    carry = v16;
    h = v17;
  }

  private void instruction840(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, 0L);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    long v17 = v12;
    carry = v16;
    l = v17;
  }

  private void instruction841(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, 0L);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    carry = v16;
  }

  private void instruction842(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    a = v13;
    carry = v17;
  }

  private void instruction843(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    b = v14;
    carry = v15;
  }

  private void instruction844(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    c = v14;
    carry = v15;
  }

  private void instruction845(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    d = v14;
    carry = v15;
  }

  private void instruction846(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    e = v14;
    carry = v15;
  }

  private void instruction847(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = (w1 & inEveryPlane(1));
    long v15 = v13;
    carry = v14;
    h = v15;
  }

  private void instruction848(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = (w1 & inEveryPlane(1));
    long v15 = v13;
    carry = v14;
    l = v15;
  }

  private void instruction849(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = (w1 & inEveryPlane(1));
    carry = v14;
  }

  private void instruction850(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = borrows(w1, w1, w1);
    long v13 = shiftedRight(w1, v12);
    store(at1, v13, -1L);
    long v14 = v13;
    long v15 = (w1 & inEveryPlane(1));
    a = v14;
    carry = v15;
  }

  private void instruction851(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, EVERY_PLANE);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    b = v13;
    carry = v17;
  }

  private void instruction852(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, EVERY_PLANE);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    c = v13;
    carry = v17;
  }

  private void instruction853(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, EVERY_PLANE);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    d = v13;
    carry = v17;
  }

  private void instruction854(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, EVERY_PLANE);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    e = v13;
    carry = v17;
  }

  private void instruction855(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, EVERY_PLANE);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    long v17 = v12;
    carry = v16;
    h = v17;
  }

  private void instruction856(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, EVERY_PLANE);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    long v17 = v12;
    carry = v16;
    l = v17;
  }

  private void instruction857(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, EVERY_PLANE);
    store(at1, v12, -1L);
    long v13 = borrows(w1, w1, w1);
    long v14 = add(w1, w1, v13);
    long v15 = borrows(v14, w1, v14);
    long v16 = v15;
    carry = v16;
  }

  private void instruction858(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = add(w1, w1, EVERY_PLANE);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = borrows(w1, w1, w1);
    long v15 = add(w1, w1, v14);
    long v16 = borrows(v15, w1, v15);
    long v17 = v16;
    a = v13;
    carry = v17;
  }

  private void instruction859(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    b = v13;
    carry = v14;
  }

  private void instruction860(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    c = v13;
    carry = v14;
  }

  private void instruction861(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    d = v13;
    carry = v14;
  }

  private void instruction862(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    e = v13;
    carry = v14;
  }

  private void instruction863(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, 0L);
    store(at1, v12, -1L);
    long v13 = (w1 & inEveryPlane(1));
    long v14 = v12;
    carry = v13;
    h = v14;
  }

  private void instruction864(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, 0L);
    store(at1, v12, -1L);
    long v13 = (w1 & inEveryPlane(1));
    long v14 = v12;
    carry = v13;
    l = v14;
  }

  private void instruction865(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, 0L);
    store(at1, v12, -1L);
    long v13 = (w1 & inEveryPlane(1));
    carry = v13;
  }

  private void instruction866(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    long v12 = shiftedRight(w1, 0L);
    store(at1, v12, -1L);
    long v13 = v12;
    long v14 = (w1 & inEveryPlane(1));
    a = v13;
    carry = v14;
  }

  private void instruction867(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFE)), -1L);
    long v12 = (w1 & inEveryPlane(0xFE));
    b = v12;
  }

  private void instruction868(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFE)), -1L);
    long v12 = (w1 & inEveryPlane(0xFE));
    c = v12;
  }

  private void instruction869(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFE)), -1L);
    long v12 = (w1 & inEveryPlane(0xFE));
    d = v12;
  }

  private void instruction870(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFE)), -1L);
    long v12 = (w1 & inEveryPlane(0xFE));
    e = v12;
  }

  private void instruction871(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFE)), -1L);
    long v12 = (w1 & inEveryPlane(0xFE));
    h = v12;
  }

  private void instruction872(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFE)), -1L);
    long v12 = (w1 & inEveryPlane(0xFE));
    l = v12;
  }

  private void instruction873(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFE)), -1L);
  }

  private void instruction874(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFE)), -1L);
    long v12 = (w1 & inEveryPlane(0xFE));
    a = v12;
  }

  private void instruction875(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFD)), -1L);
    long v12 = (w1 & inEveryPlane(0xFD));
    b = v12;
  }

  private void instruction876(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFD)), -1L);
    long v12 = (w1 & inEveryPlane(0xFD));
    c = v12;
  }

  private void instruction877(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFD)), -1L);
    long v12 = (w1 & inEveryPlane(0xFD));
    d = v12;
  }

  private void instruction878(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFD)), -1L);
    long v12 = (w1 & inEveryPlane(0xFD));
    e = v12;
  }

  private void instruction879(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFD)), -1L);
    long v12 = (w1 & inEveryPlane(0xFD));
    h = v12;
  }

  private void instruction880(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFD)), -1L);
    long v12 = (w1 & inEveryPlane(0xFD));
    l = v12;
  }

  private void instruction881(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFD)), -1L);
  }

  private void instruction882(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFD)), -1L);
    long v12 = (w1 & inEveryPlane(0xFD));
    a = v12;
  }

  private void instruction883(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFB)), -1L);
    long v12 = (w1 & inEveryPlane(0xFB));
    b = v12;
  }

  private void instruction884(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFB)), -1L);
    long v12 = (w1 & inEveryPlane(0xFB));
    c = v12;
  }

  private void instruction885(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFB)), -1L);
    long v12 = (w1 & inEveryPlane(0xFB));
    d = v12;
  }

  private void instruction886(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFB)), -1L);
    long v12 = (w1 & inEveryPlane(0xFB));
    e = v12;
  }

  private void instruction887(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFB)), -1L);
    long v12 = (w1 & inEveryPlane(0xFB));
    h = v12;
  }

  private void instruction888(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFB)), -1L);
    long v12 = (w1 & inEveryPlane(0xFB));
    l = v12;
  }

  private void instruction889(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFB)), -1L);
  }

  private void instruction890(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xFB)), -1L);
    long v12 = (w1 & inEveryPlane(0xFB));
    a = v12;
  }

  private void instruction891(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xF7)), -1L);
    long v12 = (w1 & inEveryPlane(0xF7));
    b = v12;
  }

  private void instruction892(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xF7)), -1L);
    long v12 = (w1 & inEveryPlane(0xF7));
    c = v12;
  }

  private void instruction893(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xF7)), -1L);
    long v12 = (w1 & inEveryPlane(0xF7));
    d = v12;
  }

  private void instruction894(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xF7)), -1L);
    long v12 = (w1 & inEveryPlane(0xF7));
    e = v12;
  }

  private void instruction895(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xF7)), -1L);
    long v12 = (w1 & inEveryPlane(0xF7));
    h = v12;
  }

  private void instruction896(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xF7)), -1L);
    long v12 = (w1 & inEveryPlane(0xF7));
    l = v12;
  }

  private void instruction897(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xF7)), -1L);
  }

  private void instruction898(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xF7)), -1L);
    long v12 = (w1 & inEveryPlane(0xF7));
    a = v12;
  }

  private void instruction899(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xEF)), -1L);
    long v12 = (w1 & inEveryPlane(0xEF));
    b = v12;
  }

  private void instruction900(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xEF)), -1L);
    long v12 = (w1 & inEveryPlane(0xEF));
    c = v12;
  }

  private void instruction901(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xEF)), -1L);
    long v12 = (w1 & inEveryPlane(0xEF));
    d = v12;
  }

  private void instruction902(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xEF)), -1L);
    long v12 = (w1 & inEveryPlane(0xEF));
    e = v12;
  }

  private void instruction903(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xEF)), -1L);
    long v12 = (w1 & inEveryPlane(0xEF));
    h = v12;
  }

  private void instruction904(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xEF)), -1L);
    long v12 = (w1 & inEveryPlane(0xEF));
    l = v12;
  }

  private void instruction905(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xEF)), -1L);
  }

  private void instruction906(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xEF)), -1L);
    long v12 = (w1 & inEveryPlane(0xEF));
    a = v12;
  }

  private void instruction907(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xDF)), -1L);
    long v12 = (w1 & inEveryPlane(0xDF));
    b = v12;
  }

  private void instruction908(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xDF)), -1L);
    long v12 = (w1 & inEveryPlane(0xDF));
    c = v12;
  }

  private void instruction909(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xDF)), -1L);
    long v12 = (w1 & inEveryPlane(0xDF));
    d = v12;
  }

  private void instruction910(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xDF)), -1L);
    long v12 = (w1 & inEveryPlane(0xDF));
    e = v12;
  }

  private void instruction911(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xDF)), -1L);
    long v12 = (w1 & inEveryPlane(0xDF));
    h = v12;
  }

  private void instruction912(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xDF)), -1L);
    long v12 = (w1 & inEveryPlane(0xDF));
    l = v12;
  }

  private void instruction913(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xDF)), -1L);
  }

  private void instruction914(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xDF)), -1L);
    long v12 = (w1 & inEveryPlane(0xDF));
    a = v12;
  }

  private void instruction915(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xBF)), -1L);
    long v12 = (w1 & inEveryPlane(0xBF));
    b = v12;
  }

  private void instruction916(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xBF)), -1L);
    long v12 = (w1 & inEveryPlane(0xBF));
    c = v12;
  }

  private void instruction917(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xBF)), -1L);
    long v12 = (w1 & inEveryPlane(0xBF));
    d = v12;
  }

  private void instruction918(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xBF)), -1L);
    long v12 = (w1 & inEveryPlane(0xBF));
    e = v12;
  }

  private void instruction919(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xBF)), -1L);
    long v12 = (w1 & inEveryPlane(0xBF));
    h = v12;
  }

  private void instruction920(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xBF)), -1L);
    long v12 = (w1 & inEveryPlane(0xBF));
    l = v12;
  }

  private void instruction921(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xBF)), -1L);
  }

  private void instruction922(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0xBF)), -1L);
    long v12 = (w1 & inEveryPlane(0xBF));
    a = v12;
  }

  private void instruction923(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0x7F)), -1L);
    long v12 = (w1 & inEveryPlane(0x7F));
    b = v12;
  }

  private void instruction924(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0x7F)), -1L);
    long v12 = (w1 & inEveryPlane(0x7F));
    c = v12;
  }

  private void instruction925(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0x7F)), -1L);
    long v12 = (w1 & inEveryPlane(0x7F));
    d = v12;
  }

  private void instruction926(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0x7F)), -1L);
    long v12 = (w1 & inEveryPlane(0x7F));
    e = v12;
  }

  private void instruction927(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0x7F)), -1L);
    long v12 = (w1 & inEveryPlane(0x7F));
    h = v12;
  }

  private void instruction928(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0x7F)), -1L);
    long v12 = (w1 & inEveryPlane(0x7F));
    l = v12;
  }

  private void instruction929(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0x7F)), -1L);
  }

  private void instruction930(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 & inEveryPlane(0x7F)), -1L);
    long v12 = (w1 & inEveryPlane(0x7F));
    a = v12;
  }

  private void instruction931(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(1)), -1L);
    long v12 = (w1 | inEveryPlane(1));
    b = v12;
  }

  private void instruction932(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(1)), -1L);
    long v12 = (w1 | inEveryPlane(1));
    c = v12;
  }

  private void instruction933(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(1)), -1L);
    long v12 = (w1 | inEveryPlane(1));
    d = v12;
  }

  private void instruction934(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(1)), -1L);
    long v12 = (w1 | inEveryPlane(1));
    e = v12;
  }

  private void instruction935(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(1)), -1L);
    long v12 = (w1 | inEveryPlane(1));
    h = v12;
  }

  private void instruction936(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(1)), -1L);
    long v12 = (w1 | inEveryPlane(1));
    l = v12;
  }

  private void instruction937(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(1)), -1L);
  }

  private void instruction938(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(1)), -1L);
    long v12 = (w1 | inEveryPlane(1));
    a = v12;
  }

  private void instruction939(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(2)), -1L);
    long v12 = (w1 | inEveryPlane(2));
    b = v12;
  }

  private void instruction940(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(2)), -1L);
    long v12 = (w1 | inEveryPlane(2));
    c = v12;
  }

  private void instruction941(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(2)), -1L);
    long v12 = (w1 | inEveryPlane(2));
    d = v12;
  }

  private void instruction942(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(2)), -1L);
    long v12 = (w1 | inEveryPlane(2));
    e = v12;
  }

  private void instruction943(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(2)), -1L);
    long v12 = (w1 | inEveryPlane(2));
    h = v12;
  }

  private void instruction944(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(2)), -1L);
    long v12 = (w1 | inEveryPlane(2));
    l = v12;
  }

  private void instruction945(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(2)), -1L);
  }

  private void instruction946(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(2)), -1L);
    long v12 = (w1 | inEveryPlane(2));
    a = v12;
  }

  private void instruction947(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(4)), -1L);
    long v12 = (w1 | inEveryPlane(4));
    b = v12;
  }

  private void instruction948(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(4)), -1L);
    long v12 = (w1 | inEveryPlane(4));
    c = v12;
  }

  private void instruction949(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(4)), -1L);
    long v12 = (w1 | inEveryPlane(4));
    d = v12;
  }

  private void instruction950(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(4)), -1L);
    long v12 = (w1 | inEveryPlane(4));
    e = v12;
  }

  private void instruction951(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(4)), -1L);
    long v12 = (w1 | inEveryPlane(4));
    h = v12;
  }

  private void instruction952(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(4)), -1L);
    long v12 = (w1 | inEveryPlane(4));
    l = v12;
  }

  private void instruction953(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(4)), -1L);
  }

  private void instruction954(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(4)), -1L);
    long v12 = (w1 | inEveryPlane(4));
    a = v12;
  }

  private void instruction955(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(8)), -1L);
    long v12 = (w1 | inEveryPlane(8));
    b = v12;
  }

  private void instruction956(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(8)), -1L);
    long v12 = (w1 | inEveryPlane(8));
    c = v12;
  }

  private void instruction957(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(8)), -1L);
    long v12 = (w1 | inEveryPlane(8));
    d = v12;
  }

  private void instruction958(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(8)), -1L);
    long v12 = (w1 | inEveryPlane(8));
    e = v12;
  }

  private void instruction959(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(8)), -1L);
    long v12 = (w1 | inEveryPlane(8));
    h = v12;
  }

  private void instruction960(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(8)), -1L);
    long v12 = (w1 | inEveryPlane(8));
    l = v12;
  }

  private void instruction961(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(8)), -1L);
  }

  private void instruction962(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(8)), -1L);
    long v12 = (w1 | inEveryPlane(8));
    a = v12;
  }

  private void instruction963(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x10)), -1L);
    long v12 = (w1 | inEveryPlane(0x10));
    b = v12;
  }

  private void instruction964(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x10)), -1L);
    long v12 = (w1 | inEveryPlane(0x10));
    c = v12;
  }

  private void instruction965(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x10)), -1L);
    long v12 = (w1 | inEveryPlane(0x10));
    d = v12;
  }

  private void instruction966(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x10)), -1L);
    long v12 = (w1 | inEveryPlane(0x10));
    e = v12;
  }

  private void instruction967(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x10)), -1L);
    long v12 = (w1 | inEveryPlane(0x10));
    h = v12;
  }

  private void instruction968(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x10)), -1L);
    long v12 = (w1 | inEveryPlane(0x10));
    l = v12;
  }

  private void instruction969(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x10)), -1L);
  }

  private void instruction970(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x10)), -1L);
    long v12 = (w1 | inEveryPlane(0x10));
    a = v12;
  }

  private void instruction971(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x20)), -1L);
    long v12 = (w1 | inEveryPlane(0x20));
    b = v12;
  }

  private void instruction972(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x20)), -1L);
    long v12 = (w1 | inEveryPlane(0x20));
    c = v12;
  }

  private void instruction973(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x20)), -1L);
    long v12 = (w1 | inEveryPlane(0x20));
    d = v12;
  }

  private void instruction974(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x20)), -1L);
    long v12 = (w1 | inEveryPlane(0x20));
    e = v12;
  }

  private void instruction975(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x20)), -1L);
    long v12 = (w1 | inEveryPlane(0x20));
    h = v12;
  }

  private void instruction976(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x20)), -1L);
    long v12 = (w1 | inEveryPlane(0x20));
    l = v12;
  }

  private void instruction977(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x20)), -1L);
  }

  private void instruction978(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x20)), -1L);
    long v12 = (w1 | inEveryPlane(0x20));
    a = v12;
  }

  private void instruction979(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x40)), -1L);
    long v12 = (w1 | inEveryPlane(0x40));
    b = v12;
  }

  private void instruction980(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x40)), -1L);
    long v12 = (w1 | inEveryPlane(0x40));
    c = v12;
  }

  private void instruction981(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x40)), -1L);
    long v12 = (w1 | inEveryPlane(0x40));
    d = v12;
  }

  private void instruction982(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x40)), -1L);
    long v12 = (w1 | inEveryPlane(0x40));
    e = v12;
  }

  private void instruction983(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x40)), -1L);
    long v12 = (w1 | inEveryPlane(0x40));
    h = v12;
  }

  private void instruction984(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x40)), -1L);
    long v12 = (w1 | inEveryPlane(0x40));
    l = v12;
  }

  private void instruction985(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x40)), -1L);
  }

  private void instruction986(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x40)), -1L);
    long v12 = (w1 | inEveryPlane(0x40));
    a = v12;
  }

  private void instruction987(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x80)), -1L);
    long v12 = (w1 | inEveryPlane(0x80));
    b = v12;
  }

  private void instruction988(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x80)), -1L);
    long v12 = (w1 | inEveryPlane(0x80));
    c = v12;
  }

  private void instruction989(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x80)), -1L);
    long v12 = (w1 | inEveryPlane(0x80));
    d = v12;
  }

  private void instruction990(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x80)), -1L);
    long v12 = (w1 | inEveryPlane(0x80));
    e = v12;
  }

  private void instruction991(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x80)), -1L);
    long v12 = (w1 | inEveryPlane(0x80));
    h = v12;
  }

  private void instruction992(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x80)), -1L);
    long v12 = (w1 | inEveryPlane(0x80));
    l = v12;
  }

  private void instruction993(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x80)), -1L);
  }

  private void instruction994(int pc) {
    int v0 = ((pc + 2) & 0xFFFF);
    long w0 = load(v0);
    int at1;
    if (iyh == inEveryPlane((int) iyh) && iyl == inEveryPlane((int) iyl) && w0 == inEveryPlane((int) w0)) {
      int v2 = ((((int) iyh & 0xFF) << 8) | ((int) iyl & 0xFF));
      int v3 = (((((v2 == iy()) || alignment.takesTheMachines(iy())) ? iy() : v2) + ((((int) w0 & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
      at1 = v3;
    } else {
      int v4 = iy();
      boolean v5 = alignment.takesTheMachines(v4);
      int v6 = v4;
      int v7 = pc;
      long high8 = 0, low8 = 0;
      for (int k = 0; k < 64; k += 8) {
        int v9 = ((((int) (iyh >>> k) & 0xFF) << 8) | ((int) (iyl >>> k) & 0xFF));
        int v10 = (((((v9 == v6) || v5) ? v6 : v9) + ((((int) (w0 >>> k) & 0xFF) ^ 0x80) - 0x80)) & 0xFFFF);
        int v11 = v10;
        high8 |= (long) (v11 >> 8 & 0xFF) << k;
        low8 |= (long) (v11 & 0xFF) << k;
      }
      at1 = at(high8, low8);
    }
    long w1 = load(at1);
    store(at1, (w1 | inEveryPlane(0x80)), -1L);
    long v12 = (w1 | inEveryPlane(0x80));
    a = v12;
  }

  private void instruction995(int pc) {
    int v0 = sp();
    long w0 = load(v0);
    int v1 = ((sp() + 1) & 0xFFFF);
    long w1 = load(v1);
    long v2 = w1;
    long v3 = w0;
    iyh = v2;
    iyl = v3;
  }

  private void instruction996(int pc) {
    int v0 = sp();
    long w0 = load(v0);
    int v1 = ((sp() + 1) & 0xFFFF);
    int v2 = v1;
    long w1 = load(v2);
    int v3 = v1;
    store(v3, iyh, -1L);
    int v4 = sp();
    store(v4, iyl, -1L);
    long v5 = w1;
    long v6 = w0;
    iyh = v5;
    iyl = v6;
  }

  private void instruction997(int pc) {
    int v0 = ((sp() - 2) & 0xFFFF);
    int v1 = ((v0 + 1) & 0xFFFF);
    store(v1, iyh, -1L);
    int v2 = v0;
    store(v2, iyl, -1L);
  }

  private void instruction998(int pc) {
    int v0 = ((pc + 1) & 0xFFFF);
    long w0 = load(v0);
    long v1 = sub(a, w0, 0L);
    long v2 = borrows(a, w0, v1);
    long v3 = v2;
    carry = v3;
  }
}
